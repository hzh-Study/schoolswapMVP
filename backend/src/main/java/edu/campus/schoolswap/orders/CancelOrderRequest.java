package edu.campus.schoolswap.orders;

import io.swagger.v3.oas.annotations.media.Schema;

public record CancelOrderRequest(
        @Schema(description = "卖家取消已确认订单时，确认双方已协商一致", example = "true",
                requiredMode = Schema.RequiredMode.REQUIRED)
        boolean mutuallyAgreed) { }
