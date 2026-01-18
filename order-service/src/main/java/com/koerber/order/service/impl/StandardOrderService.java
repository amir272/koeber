package com.koerber.order.service.impl;

import com.koerber.order.client.InventoryClient;
import com.koerber.order.model.Order;
import com.koerber.order.repository.OrderRepository;
import com.koerber.order.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class StandardOrderService implements OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;

    @Autowired
    public StandardOrderService(OrderRepository orderRepository, InventoryClient inventoryClient) {
        this.orderRepository = orderRepository;
        this.inventoryClient = inventoryClient;
    }

    @Override
    @Transactional
    public Order placeOrder(Long productId, Integer quantity) {
        inventoryClient.updateInventory(productId, quantity);

        String productName = inventoryClient.getProductName(productId);

        Order order = Order.builder()
                .productId(productId)
                .productName(productName)
                .quantity(quantity)
                .status("PLACED")
                .orderDate(LocalDate.now())
                .build();

        return orderRepository.save(order);
    }
}
