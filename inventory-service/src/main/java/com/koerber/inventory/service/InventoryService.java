package com.koerber.inventory.service;

import com.koerber.inventory.model.InventoryBatch;
import java.util.List;

public interface InventoryService {
    List<InventoryBatch> getInventory(Long productId);

    void updateInventory(Long productId, int quantity);
}
