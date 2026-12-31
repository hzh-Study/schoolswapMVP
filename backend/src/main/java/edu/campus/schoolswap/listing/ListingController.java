package edu.campus.schoolswap.listing;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.validation.annotation.Validated;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

@RestController
@Validated
@RequestMapping("/api/v1/listings")
@Tag(name = "商品交易", description = "商品发布、浏览、搜索和维护")
public class ListingController {
    private final ProductService products;

    public ListingController(ProductService products) { this.products = products; }

    @GetMapping
    @Operation(summary = "浏览和筛选在售商品")
    public edu.campus.schoolswap.common.PageResult<ListingView> search(@Valid @ModelAttribute ListingSearchRequest request) {
        return products.search(request);
    }

    @GetMapping("/categories")
    @Operation(summary = "获取预置商品分类")
    public List<ProductCategory> categories() { return Arrays.asList(ProductCategory.values()); }

    @GetMapping("/{productId}")
    @Operation(summary = "查看商品详情")
    public ListingView get(@PathVariable String productId) { return products.get(productId); }

    @PostMapping(consumes = "multipart/form-data")
    @Operation(summary = "发布商品并上传图片")
    @ResponseStatus(HttpStatus.CREATED)
    public ListingView create(@Valid @RequestPart("product") CreateListingRequest request,
                              @Parameter(description = "UUID 幂等键；同一请求重试时保持不变", required = true)
                              @RequestHeader("Idempotency-Key") @jakarta.validation.constraints.NotBlank
                              @jakarta.validation.constraints.Pattern(regexp = "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-8][0-9a-fA-F]{3}-[89aAbB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}")
                              String requestId,
                              @RequestPart(value = "images", required = false) List<MultipartFile> images,
                              HttpSession session) {
        return products.create((String) session.getAttribute("userId"), requestId, request, images);
    }

    @PutMapping("/{productId}")
    @Operation(summary = "修改本人发布的商品")
    public ListingView update(@PathVariable String productId, @Valid @RequestPart("product") UpdateListingRequest request,
                              HttpSession session) {
        return products.update((String) session.getAttribute("userId"), productId, request);
    }

    @DeleteMapping("/{productId}")
    @Operation(summary = "下架本人发布的商品")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void takeDown(@PathVariable String productId, HttpSession session) {
        products.takeDownOwn((String) session.getAttribute("userId"), productId);
    }
}
