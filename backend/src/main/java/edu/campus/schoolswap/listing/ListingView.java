package edu.campus.schoolswap.listing;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

public record ListingView(
        @Schema(description = "商品业务 ID", requiredMode = Schema.RequiredMode.REQUIRED)
        String productId,
        @Schema(description = "发布者业务 ID", requiredMode = Schema.RequiredMode.REQUIRED)
        String sellerId,
        @Schema(description = "发布者昵称", requiredMode = Schema.RequiredMode.REQUIRED)
        String sellerName,
        @Schema(description = "商品名称", requiredMode = Schema.RequiredMode.REQUIRED)
        String title,
        @Schema(description = "商品情况描述", requiredMode = Schema.RequiredMode.REQUIRED)
        String description,
        @Schema(description = "商品分类", requiredMode = Schema.RequiredMode.REQUIRED)
        ProductCategory category,
        @Schema(description = "人民币价格", requiredMode = Schema.RequiredMode.REQUIRED)
        BigDecimal price,
        @Schema(description = "商品成色", requiredMode = Schema.RequiredMode.REQUIRED)
        ProductCondition condition,
        @Schema(description = "校园取货地点", requiredMode = Schema.RequiredMode.REQUIRED)
        String pickupLocation,
        @Schema(description = "商品状态", requiredMode = Schema.RequiredMode.REQUIRED)
        ProductStatus status,
        @Schema(description = "发布时间", requiredMode = Schema.RequiredMode.REQUIRED)
        String createTime,
        @Schema(description = "商品图片 URL 列表", requiredMode = Schema.RequiredMode.REQUIRED)
        List<String> images) { }
