package edu.campus.schoolswap.orders;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "订单交易", description = "商品订单创建、确认、取消和完成")
public class OrderController {
    private final OrderService orders;

    public OrderController(OrderService orders) { this.orders = orders; }

    @PostMapping
    @Operation(summary = "创建商品订单并占用商品")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderView create(@Valid @RequestBody CreateOrderRequest request,
                            @Parameter(description = "UUID 幂等键；同一请求重试时保持不变", required = true)
                            @org.springframework.web.bind.annotation.RequestHeader("Idempotency-Key")
                            @jakarta.validation.constraints.Pattern(regexp = "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-8][0-9a-fA-F]{3}-[89aAbB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}") String requestId,
                            HttpSession session) {
        return orders.create((String) session.getAttribute("userId"), requestId, request);
    }

    @GetMapping
    @Operation(summary = "查看当前用户作为买家或卖家的订单")
    public List<OrderView> mine(HttpSession session) {
        return orders.listMine((String) session.getAttribute("userId"));
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "查看订单详情")
    public OrderView get(@PathVariable String orderId, HttpSession session) {
        return orders.get((String) session.getAttribute("userId"), orderId);
    }

    @PostMapping("/{orderId}/confirm")
    @Operation(summary = "卖家确认待处理订单")
    public OrderView confirm(@PathVariable String orderId, HttpSession session) {
        return orders.confirm((String) session.getAttribute("userId"), orderId);
    }

    @PostMapping("/{orderId}/cancel")
    @Operation(summary = "买家取消待处理订单或卖家拒绝/协商取消订单")
    public OrderView cancel(@PathVariable String orderId,
                            @RequestBody(required = false) CancelOrderRequest request, HttpSession session) {
        return orders.cancel((String) session.getAttribute("userId"), orderId,
                request != null && request.mutuallyAgreed());
    }

    @PostMapping("/{orderId}/complete")
    @Operation(summary = "卖家完成已确认订单")
    public OrderView complete(@PathVariable String orderId, HttpSession session) {
        return orders.complete((String) session.getAttribute("userId"), orderId);
    }
}
