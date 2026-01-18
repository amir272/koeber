package com.koerber.order.controller;

import com.koerber.order.dto.OrderRequest;
import com.koerber.order.dto.OrderResponse;
import com.koerber.order.model.Order;
import com.koerber.order.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    @Mock
    private OrderService orderService;

    @InjectMocks
    private OrderController controller;

    @Test
    void testPlaceOrder_Success() {
        OrderRequest request = new OrderRequest();
        request.setProductId(1001L);
        request.setQuantity(2);

        Order order = Order.builder()
                .orderId(5012L)
                .productId(1001L)
                .productName("Laptop")
                .quantity(2)
                .status("PLACED")
                .build();

        when(orderService.placeOrder(1001L, 2)).thenReturn(order);

        ResponseEntity<Object> response = controller.placeOrder(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof OrderResponse);
        OrderResponse body = (OrderResponse) response.getBody();
        assertEquals(5012L, body.getOrderId());
        assertEquals("Laptop", body.getProductName());
    }

    @Test
    void testPlaceOrder_Failure() {
        OrderRequest request = new OrderRequest();
        request.setProductId(1001L);
        request.setQuantity(2);

        when(orderService.placeOrder(1001L, 2)).thenThrow(new RuntimeException("Error"));

        ResponseEntity<Object> response = controller.placeOrder(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Error", response.getBody());
    }
}
