package com.maxfit.maxfit.Controller;



import com.maxfit.maxfit.DTO.OrderDetailsResponse;
import com.maxfit.maxfit.DTO.OrderRequest;
import com.maxfit.maxfit.DTO.OrderResponse;
import com.maxfit.maxfit.Entity.Order;
import com.maxfit.maxfit.services.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<?> placeOrder(@Valid @RequestBody OrderRequest request) {
        orderService.placeOrder(request);
        return ResponseEntity.ok("Order placed successfully");
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDetailsResponse> getOrderDetails(
            @PathVariable Long orderId
    ) {
        return ResponseEntity.ok(
                orderService.getOrderDetails(orderId)
        );
    }
    @GetMapping("/my")
    public ResponseEntity<List<OrderResponse>> myOrders() {
        return ResponseEntity.ok(orderService.getMyOrders());
    }


}
