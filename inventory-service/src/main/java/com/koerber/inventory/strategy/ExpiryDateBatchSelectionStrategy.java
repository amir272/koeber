package com.koerber.inventory.strategy;

import com.koerber.inventory.model.InventoryBatch;
import org.springframework.stereotype.Component;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Component("expiryDateStrategy")
public class ExpiryDateBatchSelectionStrategy implements BatchSelectionStrategy {

    @Override
    public List<InventoryBatch> sortBatches(List<InventoryBatch> batches) {
        return batches.stream()
                .sorted(Comparator.comparing(InventoryBatch::getExpiryDate))
                .collect(Collectors.toList());
    }
}
