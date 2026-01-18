package com.koerber.inventory.controller;

import com.koerber.inventory.dto.InventoryUpdateRequest;
import com.koerber.inventory.model.InventoryBatch;
import com.koerber.inventory.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryControllerTest {

    @Mock
    private InventoryService inventoryService;

    @InjectMocks
    private InventoryController controller;

    @Test
    void testGetInventory() {
        Long productId = 1001L;
        InventoryBatch batch = InventoryBatch.builder().productId(productId).productName("Test").quantity(10).build();
        when(inventoryService.getInventory(productId)).thenReturn(Collections.singletonList(batch));

        ResponseEntity<Map<String, Object>> response = controller.getInventory(productId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Test", response.getBody().get("productName"));
        List<InventoryBatch> batches = (List<InventoryBatch>) response.getBody().get("batches");
        assertEquals(1, batches.size());
    }

    @Test
    void testUpdateInventory_Success() {
        InventoryUpdateRequest request = new InventoryUpdateRequest();
        request.setProductId(1001L);
        request.setQuantity(5);

        doNothing().when(inventoryService).updateInventory(1001L, 5);

        ResponseEntity<String> response = controller.updateInventory(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Inventory updated successfully", response.getBody());
    }

    @Test
    void testUpdateInventory_Failure() {
        InventoryUpdateRequest request = new InventoryUpdateRequest();
        request.setProductId(1001L);
        request.setQuantity(5);

        doThrow(new RuntimeException("Insufficient stock")).when(inventoryService).updateInventory(1001L, 5);

        ResponseEntity<String> response = controller.updateInventory(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Insufficient stock", response.getBody());
    }
}
