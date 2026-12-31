package edu.campus.schoolswap.listing;

import java.math.BigDecimal;

public record ProductRow(long id, String productId, String sellerId, String sellerName,
                         String title, String description, String category, BigDecimal price,
                         String condition, String pickupLocation, int status, String createTime,
                         String requestFingerprint) { }
