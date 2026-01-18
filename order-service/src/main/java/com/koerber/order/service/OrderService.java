package com.koerber.order.service;

import com.koerber.order.model.Order;

public interface OrderService {
    Order placeOrder(Long productId, Integer quantity);
}
