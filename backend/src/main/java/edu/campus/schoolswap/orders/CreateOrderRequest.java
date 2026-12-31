package edu.campus.schoolswap.orders;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateOrderRequest(
        @Schema(description = "要购买的商品业务 ID", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String productId,
        @Schema(description = "本次交易联系人", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Size(max = 40) String contactName,
        @Schema(description = "本次交易联系电话", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Pattern(regexp = "1[3-9]\\d{9}") String contactPhone,
        @Schema(description = "给卖家的交易备注", example = "今晚六点方便取吗")
        @Size(max = 500) String note) { }
