package com.koerber.inventory.controller;

import com.koerber.inventory.dto.InventoryUpdateRequest;
import com.koerber.inventory.model.InventoryBatch;
import com.koerber.inventory.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    @Autowired
    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/{productId}")
    public ResponseEntity<Map<String, Object>> getInventory(@PathVariable Long productId) {
        List<InventoryBatch> batches = inventoryService.getInventory(productId);

        Map<String, Object> response = new HashMap<>();
        response.put("productId", productId);
        String productName = batches.isEmpty() ? "Unknown" : batches.get(0).getProductName();
        response.put("productName", productName);
        response.put("batches", batches);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/update")
    public ResponseEntity<String> updateInventory(@RequestBody InventoryUpdateRequest request) {
        try {
            inventoryService.updateInventory(request.getProductId(), request.getQuantity());
            return ResponseEntity.ok("Inventory updated successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
