package edu.campus.schoolswap.listing;

import edu.campus.schoolswap.auth.UserAccount;
import edu.campus.schoolswap.auth.UserMapper;
import edu.campus.schoolswap.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import edu.campus.schoolswap.common.PageResult;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
public class ProductService {
    private final ProductMapper products;
    private final ProductImageMapper images;
    private final UserMapper users;
    private final ImageStorageService storage;

    public ProductService(ProductMapper products, ProductImageMapper images, UserMapper users,
                          ImageStorageService storage) {
        this.products = products;
        this.images = images;
        this.users = users;
        this.storage = storage;
    }

    @Transactional
    public ListingView create(String sellerId, String requestId, CreateListingRequest request, List<MultipartFile> files) {
        requireActiveUser(sellerId);
        String fingerprint = requestFingerprint(request, files);
        ProductRow existing = products.findByRequestId(sellerId, requestId);
        if (existing != null) return replay(existing, fingerprint);

        String productId = UUID.randomUUID().toString();
        List<String> paths = storage.store(files);
        try {
            products.insert(productId, sellerId, requestId, fingerprint, request);
        } catch (DuplicateKeyException exception) {
            storage.delete(paths);
            ProductRow duplicate = products.findByRequestIdForUpdate(sellerId, requestId);
            if (duplicate != null) return replay(duplicate, fingerprint);
            throw exception;
        }
        try {
            for (int index = 0; index < paths.size(); index++) {
                images.insert(UUID.randomUUID().toString(), productId, paths.get(index), index);
            }
            return view(products.findById(productId));
        } catch (RuntimeException exception) {
            storage.delete(paths);
            throw exception;
        }
    }

    private ListingView replay(ProductRow existing, String requestFingerprint) {
        if (!MessageDigest.isEqual(existing.requestFingerprint().getBytes(StandardCharsets.US_ASCII),
                requestFingerprint.getBytes(StandardCharsets.US_ASCII))) {
            throw new ApiException(HttpStatus.CONFLICT, "IDEMPOTENCY_KEY_REUSED",
                    "同一幂等键不能用于不同的商品内容");
        }
        return view(existing);
    }

    private String requestFingerprint(CreateListingRequest request, List<MultipartFile> files) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            updateDigest(digest, request.title());
            updateDigest(digest, request.description());
            updateDigest(digest, request.category().name());
            updateDigest(digest, request.price().toPlainString());
            updateDigest(digest, request.condition().name());
            updateDigest(digest, request.pickupLocation());
            List<MultipartFile> uploads = files == null ? List.of() : files.stream()
                    .filter(file -> !file.isEmpty()).toList();
            if (uploads.size() > 3) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_IMAGE", "商品图片最多上传 3 张");
            }
            for (MultipartFile file : uploads) {
                if (file.getSize() > 5L * 1024 * 1024) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_IMAGE", "单张图片不能超过 5 MB");
                }
                String contentType = file.getContentType() == null ? "" : file.getContentType();
                if (!contentType.equals("image/png") && !contentType.equals("image/jpeg")) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_IMAGE", "仅支持 PNG 或 JPEG 图片");
                }
                updateDigest(digest, contentType);
                updateDigest(digest, Long.toString(file.getSize()));
                digest.update(file.getBytes());
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        } catch (java.io.IOException exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_IMAGE", "无法读取商品图片");
        }
    }

    private void updateDigest(MessageDigest digest, String value) {
        digest.update(value.getBytes(StandardCharsets.UTF_8));
        digest.update((byte) 0);
    }

    public PageResult<ListingView> search(ListingSearchRequest request) {
        String safeKeyword = request.keyword() == null ? null : request.keyword().trim();
        PageHelper.startPage(request.pageOrDefault(), request.sizeOrDefault());
        PageInfo<ProductRow> page = new PageInfo<>(products.search(safeKeyword,
                request.category() == null ? null : request.category().name(), request.minPrice(), request.maxPrice()));
        return new PageResult<>(page.getList().stream().map(this::view).toList(), page.getPageNum(),
                page.getPageSize(), page.getTotal(), page.getPages());
    }

    public ListingView get(String productId) {
        ProductRow product = products.findById(productId);
        if (product == null || product.status() != 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "LISTING_NOT_FOUND", "商品不存在或已下架");
        }
        return view(product);
    }

    @Transactional
    public ListingView update(String sellerId, String productId, UpdateListingRequest request) {
        requireActiveUser(sellerId);
        ProductRow current = requireProduct(productId);
        requireOwnerAndOnSale(current, sellerId);
        products.updateOwned(productId, sellerId, request);
        ProductRow updated = requireProduct(productId);
        if (updated.status() != 0) throw conflict("商品状态已变化，请刷新后重试");
        return view(updated);
    }

    @Transactional
    public void takeDownOwn(String sellerId, String productId) {
        requireActiveUser(sellerId);
        ProductRow current = requireProduct(productId);
        if (!current.sellerId().equals(sellerId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "LISTING_OWNER_REQUIRED", "只能维护自己发布的商品");
        }
        if (current.status() != 0 && current.status() != 3) throw conflict("当前商品状态不能执行此操作");
        products.setOwnedStatus(productId, sellerId, 2);
    }

    @Transactional
    public void adminTakeDown(String adminId, String productId) {
        UserAccount admin = users.findByUserId(adminId);
        if (admin == null || !admin.isActive()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "LOGIN_REQUIRED", "请先登录");
        }
        if (!admin.isAdmin()) throw new ApiException(HttpStatus.FORBIDDEN, "ADMIN_REQUIRED", "仅管理员可以执行此操作");
        ProductRow product = requireProduct(productId);
        if (product.status() == 2) return;
        if ((product.status() != 0 && product.status() != 3) || products.takeDown(productId) != 1) {
            throw conflict("商品状态已变化，请刷新后重试");
        }
    }

    private ProductRow requireProduct(String productId) {
        ProductRow product = products.findById(productId);
        if (product == null) throw new ApiException(HttpStatus.NOT_FOUND, "LISTING_NOT_FOUND", "商品不存在");
        return product;
    }

    private void requireActiveUser(String userId) {
        UserAccount user = users.findByUserId(userId);
        if (user == null) throw new ApiException(HttpStatus.UNAUTHORIZED, "LOGIN_REQUIRED", "请先登录");
        if (!user.isActive()) throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_DISABLED", "账号已停用");
    }

    private void requireOwnerAndOnSale(ProductRow product, String sellerId) {
        if (!product.sellerId().equals(sellerId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "LISTING_OWNER_REQUIRED", "只能维护自己发布的商品");
        }
        if (product.status() != 0) throw conflict("当前商品状态不能执行此操作");
    }

    private ListingView view(ProductRow row) {
        if (row == null) throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "LISTING_LOAD_FAILED", "商品读取失败");
        List<String> imageUrls = images.findByProductId(row.productId()).stream()
                .map(image -> storage.url(image.relativePath())).toList();
        return new ListingView(row.productId(), row.sellerId(), row.sellerName(), row.title(), row.description(),
                ProductCategory.valueOf(row.category()), row.price(), ProductCondition.valueOf(row.condition()),
                row.pickupLocation(), ProductStatus.values()[row.status()], row.createTime(), imageUrls);
    }

    private ApiException conflict(String message) {
        return new ApiException(HttpStatus.CONFLICT, "LISTING_STATE_CONFLICT", message);
    }
}
