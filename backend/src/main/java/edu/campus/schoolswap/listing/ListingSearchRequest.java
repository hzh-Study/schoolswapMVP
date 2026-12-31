package edu.campus.schoolswap.listing;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "商品搜索和分页条件")
public record ListingSearchRequest(
        @Schema(description = "标题或描述关键词") @Size(max = 80) String keyword,
        @Schema(description = "商品分类") ProductCategory category,
        @Schema(description = "最低价格") @DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal minPrice,
        @Schema(description = "最高价格") @DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal maxPrice,
        @Schema(description = "页码，从 1 开始", example = "1") @Min(1) Integer page,
        @Schema(description = "每页条数，最大 100", example = "12") @Min(1) @Max(100) Integer size) {

    @AssertTrue(message = "最低价格不能高于最高价格")
    public boolean isPriceRangeValid() {
        return minPrice == null || maxPrice == null || minPrice.compareTo(maxPrice) <= 0;
    }

    public int pageOrDefault() { return page == null ? 1 : page; }
    public int sizeOrDefault() { return size == null ? 12 : size; }
}
