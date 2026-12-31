package edu.campus.schoolswap.orders;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

public record OrderView(
        @Schema(description = "订单业务 ID", requiredMode = Schema.RequiredMode.REQUIRED)
        String orderId,
        @Schema(description = "商品业务 ID", requiredMode = Schema.RequiredMode.REQUIRED)
        String productId,
        @Schema(description = "商品名称快照", requiredMode = Schema.RequiredMode.REQUIRED)
        String productTitle,
        @Schema(description = "买家业务 ID", requiredMode = Schema.RequiredMode.REQUIRED)
        String buyerId,
        @Schema(description = "买家昵称", requiredMode = Schema.RequiredMode.REQUIRED)
        String buyerName,
        @Schema(description = "卖家业务 ID", requiredMode = Schema.RequiredMode.REQUIRED)
        String sellerId,
        @Schema(description = "卖家昵称", requiredMode = Schema.RequiredMode.REQUIRED)
        String sellerName,
        @Schema(description = "下单时人民币价格", requiredMode = Schema.RequiredMode.REQUIRED)
        BigDecimal productPrice,
        @Schema(description = "本次交易联系人", requiredMode = Schema.RequiredMode.REQUIRED)
        String contactName,
        @Schema(description = "本次交易联系电话", requiredMode = Schema.RequiredMode.REQUIRED)
        String contactPhone,
        @Schema(description = "交易备注", requiredMode = Schema.RequiredMode.REQUIRED)
        String note,
        @Schema(description = "订单状态", requiredMode = Schema.RequiredMode.REQUIRED)
        OrderStatus status,
        @Schema(description = "取消原因代码", requiredMode = Schema.RequiredMode.REQUIRED)
        String cancelReason,
        @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
        String createTime,
        @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
        String updateTime) { }
