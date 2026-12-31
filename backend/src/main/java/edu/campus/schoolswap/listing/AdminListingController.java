package edu.campus.schoolswap.listing;

import jakarta.servlet.http.HttpSession;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/listings")
@Tag(name = "商品审核", description = "预置管理员的违规商品处理操作")
public class AdminListingController {
    private final ProductService products;

    public AdminListingController(ProductService products) { this.products = products; }

    @PostMapping("/{productId}/takedown")
    @Operation(summary = "下架违规商品")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void takeDown(@PathVariable String productId, HttpSession session) {
        products.adminTakeDown((String) session.getAttribute("userId"), productId);
    }
}
