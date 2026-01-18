package com.koerber.inventory.service.impl;

import com.koerber.inventory.model.InventoryBatch;
import com.koerber.inventory.repository.InventoryRepository;
import com.koerber.inventory.service.InventoryService;
import com.koerber.inventory.strategy.BatchSelectionStrategy;
import com.koerber.inventory.strategy.InventoryStrategyFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StandardInventoryService implements InventoryService {

    private final InventoryRepository repository;
    private final InventoryStrategyFactory strategyFactory;

    @Autowired
    public StandardInventoryService(InventoryRepository repository, InventoryStrategyFactory strategyFactory) {
        this.repository = repository;
        this.strategyFactory = strategyFactory;
    }

    @Override
    public List<InventoryBatch> getInventory(Long productId) {
        List<InventoryBatch> batches = repository.findByProductId(productId);
        BatchSelectionStrategy strategy = strategyFactory.getStrategy("expiryDateStrategy");
        return strategy.sortBatches(batches);
    }

    @Override
    @Transactional
    public void updateInventory(Long productId, int quantityToDeduct) {
        List<InventoryBatch> batches = getInventory(productId);

        int remainingToDeduct = quantityToDeduct;

        for (InventoryBatch batch : batches) {
            if (remainingToDeduct <= 0)
                break;

            if (batch.getQuantity() > 0) {
                int available = batch.getQuantity();
                if (available >= remainingToDeduct) {
                    batch.setQuantity(available - remainingToDeduct);
                    remainingToDeduct = 0;
                } else {
                    batch.setQuantity(0);
                    remainingToDeduct -= available;
                }
                repository.save(batch);
            }
        }

        if (remainingToDeduct > 0) {
            throw new RuntimeException("Insufficient inventory for product: " + productId);
        }
    }
}
