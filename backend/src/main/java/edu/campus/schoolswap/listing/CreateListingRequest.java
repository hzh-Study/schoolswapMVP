package edu.campus.schoolswap.listing;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

public record CreateListingRequest(
        @Schema(description = "商品名称，2 至 80 字", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Size(min = 2, max = 80) String title,
        @Schema(description = "商品情况描述", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Size(min = 5, max = 2000) String description,
        @Schema(description = "预置商品分类", example = "TEXTBOOK", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull ProductCategory category,
        @Schema(description = "人民币价格，最多两位小数", example = "28.50", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal price,
        @Schema(description = "商品成色", example = "GOOD", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull ProductCondition condition,
        @Schema(description = "校园取货地点", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Size(max = 120) String pickupLocation) { }
