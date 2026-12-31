package edu.campus.schoolswap.orders;

import edu.campus.schoolswap.auth.UserAccount;
import edu.campus.schoolswap.auth.UserMapper;
import edu.campus.schoolswap.common.ApiException;
import edu.campus.schoolswap.listing.ProductMapper;
import edu.campus.schoolswap.listing.ProductRow;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {
    private final OrderMapper orders;
    private final ProductMapper products;
    private final UserMapper users;

    public OrderService(OrderMapper orders, ProductMapper products, UserMapper users) {
        this.orders = orders;
        this.products = products;
        this.users = users;
    }

    @Transactional
    public OrderView create(String buyerId, String requestId, CreateOrderRequest request) {
        requireActiveUser(buyerId);
        String fingerprint = requestFingerprint(request);
        OrderRow replay = orders.findByRequestId(buyerId, requestId);
        if (replay != null) return replay(replay, fingerprint);
        ProductRow product = products.findById(request.productId());
        if (product == null) throw notFound();
        UserAccount seller = users.findByUserId(product.sellerId());
        if (seller == null || !seller.isActive()) {
            throw new ApiException(HttpStatus.CONFLICT, "SELLER_UNAVAILABLE", "卖家账号当前不可用");
        }
        if (product.sellerId().equals(buyerId)) {
            throw new ApiException(HttpStatus.CONFLICT, "CANNOT_BUY_OWN_LISTING", "不能购买自己发布的商品");
        }
        String orderId = UUID.randomUUID().toString();
        try {
            if (product.status() != 0 || products.reserveForOrder(product.productId()) != 1) {
                OrderRow duplicate = orders.findByRequestIdForUpdate(buyerId, requestId);
                if (duplicate != null) return replay(duplicate, fingerprint);
                throw new ApiException(HttpStatus.CONFLICT, "LISTING_ALREADY_RESERVED", "商品已被其他订单占用或下架");
            }
            orders.insert(orderId, product.productId(), buyerId, product.sellerId(), product.price(), requestId,
                    fingerprint, request);
        } catch (DuplicateKeyException exception) {
            OrderRow duplicate = orders.findByRequestIdForUpdate(buyerId, requestId);
            if (duplicate != null) return replay(duplicate, fingerprint);
            throw exception;
        }
        return view(requireOrder(orderId));
    }

    private OrderView replay(OrderRow existing, String fingerprint) {
        if (!MessageDigest.isEqual(existing.requestFingerprint().getBytes(StandardCharsets.US_ASCII),
                fingerprint.getBytes(StandardCharsets.US_ASCII))) {
            throw new ApiException(HttpStatus.CONFLICT, "IDEMPOTENCY_KEY_REUSED", "同一幂等键不能用于不同的订单内容");
        }
        return view(existing);
    }

    private String requestFingerprint(CreateOrderRequest request) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            for (String value : List.of(request.productId(), request.contactName(), request.contactPhone(),
                    request.note() == null ? "" : request.note())) {
                digest.update(value.getBytes(StandardCharsets.UTF_8));
                digest.update((byte) 0);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    public List<OrderView> listMine(String userId) {
        requireActiveUser(userId);
        return orders.findForParticipant(userId).stream().map(this::view).toList();
    }

    public OrderView get(String userId, String orderId) {
        requireActiveUser(userId);
        OrderRow order = requireOrder(orderId);
        requireParticipant(order, userId);
        return view(order);
    }

    @Transactional
    public OrderView confirm(String sellerId, String orderId) {
        requireActiveUser(sellerId);
        OrderRow order = requireOrder(orderId);
        requireSeller(order, sellerId);
        if (order.status() != 0 || orders.confirm(orderId, sellerId) != 1) throw conflict();
        return view(requireOrder(orderId));
    }

    @Transactional
    public OrderView cancel(String actorId, String orderId, boolean mutuallyAgreed) {
        requireActiveUser(actorId);
        OrderRow order = requireOrder(orderId);
        requireParticipant(order, actorId);
        int changed;
        if (order.buyerId().equals(actorId)) {
            if (order.status() != 0) throw conflict();
            changed = orders.cancelByBuyer(orderId, actorId);
        } else if (order.status() == 0) {
            changed = orders.rejectBySeller(orderId, actorId);
        } else if (order.status() == 1 && mutuallyAgreed) {
            changed = orders.cancelBySeller(orderId, actorId);
        } else if (order.status() == 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "MUTUAL_AGREEMENT_REQUIRED", "取消已确认订单前需要双方协商一致");
        } else {
            throw conflict();
        }
        if (changed != 1) throw conflict();
        products.restoreReserved(order.productId());
        return view(requireOrder(orderId));
    }

    @Transactional
    public OrderView complete(String sellerId, String orderId) {
        requireActiveUser(sellerId);
        OrderRow order = requireOrder(orderId);
        requireSeller(order, sellerId);
        if (order.status() != 1 || orders.complete(orderId, sellerId) != 1) throw conflict();
        if (products.markSold(order.productId()) != 1) throw conflict();
        return view(requireOrder(orderId));
    }

    private void requireActiveUser(String userId) {
        UserAccount user = users.findByUserId(userId);
        if (user == null) throw new ApiException(HttpStatus.UNAUTHORIZED, "LOGIN_REQUIRED", "请先登录");
        if (!user.isActive()) throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_DISABLED", "账号已停用");
    }

    private OrderRow requireOrder(String orderId) {
        OrderRow order = orders.findById(orderId);
        if (order == null) throw new ApiException(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "订单不存在");
        return order;
    }

    private void requireParticipant(OrderRow order, String userId) {
        if (!order.buyerId().equals(userId) && !order.sellerId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ORDER_PARTICIPANT_REQUIRED", "仅订单双方可以查看或操作订单");
        }
    }

    private void requireSeller(OrderRow order, String sellerId) {
        if (!order.sellerId().equals(sellerId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ORDER_SELLER_REQUIRED", "仅卖家可以执行此操作");
        }
    }

    private OrderView view(OrderRow order) {
        return new OrderView(order.orderId(), order.productId(), order.productTitle(), order.buyerId(),
                order.buyerName(), order.sellerId(), order.sellerName(), order.productPrice(), order.contactName(),
                order.contactPhone(), order.note(), OrderStatus.values()[order.status()], order.cancelReason(),
                order.createTime(), order.updateTime());
    }

    private ApiException notFound() {
        return new ApiException(HttpStatus.NOT_FOUND, "LISTING_NOT_FOUND", "商品不存在或已下架");
    }

    private ApiException conflict() {
        return new ApiException(HttpStatus.CONFLICT, "ORDER_STATE_CONFLICT", "订单状态已变化，请刷新后重试");
    }
}
