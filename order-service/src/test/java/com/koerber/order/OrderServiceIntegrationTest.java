package com.koerber.order;

import com.koerber.order.dto.OrderRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import org.springframework.boot.test.mock.mockito.MockBean;
import com.koerber.order.client.InventoryClient;
import static org.mockito.Mockito.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrderServiceIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @MockBean
    private InventoryClient inventoryClient;

    @Test
    void testPlaceOrderIntegration() {
        Long productId = 1001L;
        doNothing().when(inventoryClient).updateInventory(productId, 1);
        when(inventoryClient.getProductName(productId)).thenReturn("MockProduct");

        OrderRequest request = new OrderRequest();
        request.setProductId(productId);
        request.setQuantity(1);

        String url = "http://localhost:" + port + "/order";
        ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

        if (response.getStatusCodeValue() != 200) {
            System.err.println("Order Creation Failed: " + response.getBody());
        }
        assertEquals(200, response.getStatusCodeValue(), "Response Body: " + response.getBody());
        assertTrue(response.getBody().contains("orderId"));
    }
}
