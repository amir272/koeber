package com.koerber.order.service.impl;

import com.koerber.order.client.InventoryClient;
import com.koerber.order.model.Order;
import com.koerber.order.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StandardOrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private InventoryClient inventoryClient;

    @InjectMocks
    private StandardOrderService orderService;

    @Test
    void testPlaceOrder_Success() {
        Long productId = 1001L;
        Integer quantity = 5;
        String productName = "Laptop";

        doNothing().when(inventoryClient).updateInventory(productId, quantity);
        when(inventoryClient.getProductName(productId)).thenReturn(productName);

        Order savedOrder = Order.builder()
                .orderId(1L)
                .productId(productId)
                .productName(productName)
                .quantity(quantity)
                .status("PLACED")
                .orderDate(LocalDate.now())
                .build();

        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        Order result = orderService.placeOrder(productId, quantity);

        assertNotNull(result);
        assertEquals(productId, result.getProductId());
        assertEquals("PLACED", result.getStatus());
        assertEquals(productName, result.getProductName());

        verify(inventoryClient).updateInventory(productId, quantity);
        verify(inventoryClient).getProductName(productId);
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void testPlaceOrder_InventoryFailure() {
        Long productId = 1001L;
        Integer quantity = 5;

        doThrow(new RuntimeException("Insufficient dummy stock")).when(inventoryClient).updateInventory(productId,
                quantity);

        assertThrows(RuntimeException.class, () -> orderService.placeOrder(productId, quantity));

        verify(orderRepository, never()).save(any(Order.class));
    }
}
