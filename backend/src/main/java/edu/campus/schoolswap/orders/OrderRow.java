package edu.campus.schoolswap.orders;

import java.math.BigDecimal;

public record OrderRow(long id, String orderId, String productId, String buyerId, String sellerId,
                       String productTitle, String buyerName, String sellerName, BigDecimal productPrice,
                       String contactName, String contactPhone, String note, int status,
                       String cancelReason, String createTime, String updateTime, String requestFingerprint) { }
