package com.koerber.order.controller;

import com.koerber.order.dto.OrderRequest;
import com.koerber.order.dto.OrderResponse;
import com.koerber.order.model.Order;
import com.koerber.order.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;

@RestController
@RequestMapping("/order")
public class OrderController {

    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Object> placeOrder(@RequestBody OrderRequest request) {
        try {
            Order order = orderService.placeOrder(request.getProductId(), request.getQuantity());

            OrderResponse response = OrderResponse.builder()
                    .orderId(order.getOrderId())
                    .productId(order.getProductId())
                    .productName(order.getProductName())
                    .quantity(order.getQuantity())
                    .status(order.getStatus())
                    .reservedFromBatchIds(Collections.emptyList())
                    .message("Order placed. Inventory reserved.")
                    .build();

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
