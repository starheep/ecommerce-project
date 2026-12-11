
package com.project.ecommerce.controllers;

import com.project.ecommerce.payload.OrderDTO;
import com.project.ecommerce.payload.OrderRequestDTO;
import com.project.ecommerce.payload.OrderStatusUpdateRequestDTO;
import com.project.ecommerce.payload.OrderStatusHistoryDTO;
import com.project.ecommerce.service.OrderService;
import com.project.ecommerce.util.AuthUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final AuthUtil authUtil;

    @PostMapping("/order/user/payment/{paymentType}")
    public ResponseEntity<OrderDTO> orderProducts(
            @PathVariable String paymentType,
            @Valid @RequestBody OrderRequestDTO orderRequest
    ) {

        String emailId = authUtil.loggedInEmail();

        OrderDTO order = orderService.placeOrder(
                emailId,
                orderRequest.getAddressId(),
                paymentType,
                null,
                null,
                null,
                null
        );

        return new ResponseEntity<>(order, HttpStatus.CREATED);
    }

    @GetMapping("/order/user/orders")
    public ResponseEntity<List<OrderDTO>> getUserOrders() {

        String emailId = authUtil.loggedInEmail();

        return ResponseEntity.ok(
                orderService.getUserOrders(emailId)
        );
    }

    @GetMapping("/order/user/orders/{orderId}")
    public ResponseEntity<OrderDTO> getUserOrderById(
            @PathVariable Long orderId
    ) {

        String emailId = authUtil.loggedInEmail();

        return ResponseEntity.ok(
                orderService.getUserOrderById(emailId, orderId)
        );
    }

    // Admin: Update order status
    @PutMapping("/admin/orders/{orderId}/status")
    public ResponseEntity<OrderDTO> updateOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody OrderStatusUpdateRequestDTO request
    ) {

        String adminEmail = authUtil.loggedInEmail();

        return ResponseEntity.ok(
                orderService.updateOrderStatus(
                        orderId,
                        request.getOrderStatus(),
                        adminEmail
                )
        );
    }

    // Customer: Get order status history
    @GetMapping("/order/user/orders/{orderId}/history")
    public ResponseEntity<List<OrderStatusHistoryDTO>> getOrderStatusHistory(
            @PathVariable Long orderId
    ) {

        String emailId = authUtil.loggedInEmail();

        return ResponseEntity.ok(
                orderService.getOrderStatusHistory(emailId, orderId)
        );
    }
}
