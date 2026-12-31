package edu.campus.schoolswap.orders;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface OrderMapper {
    int insert(@Param("orderId") String orderId, @Param("productId") String productId,
               @Param("buyerId") String buyerId, @Param("sellerId") String sellerId,
               @Param("price") BigDecimal price, @Param("requestId") String requestId,
               @Param("fingerprint") String fingerprint, @Param("request") CreateOrderRequest request);
    OrderRow findByRequestId(@Param("buyerId") String buyerId, @Param("requestId") String requestId);
    OrderRow findByRequestIdForUpdate(@Param("buyerId") String buyerId, @Param("requestId") String requestId);
    OrderRow findById(@Param("orderId") String orderId);
    List<OrderRow> findForParticipant(@Param("userId") String userId);
    int confirm(@Param("orderId") String orderId, @Param("sellerId") String sellerId);
    int cancelByBuyer(@Param("orderId") String orderId, @Param("buyerId") String buyerId);
    int rejectBySeller(@Param("orderId") String orderId, @Param("sellerId") String sellerId);
    int cancelBySeller(@Param("orderId") String orderId, @Param("sellerId") String sellerId);
    int complete(@Param("orderId") String orderId, @Param("sellerId") String sellerId);
}
