package com.koerber.inventory.strategy;

import com.koerber.inventory.model.InventoryBatch;
import java.util.List;

public interface BatchSelectionStrategy {
    List<InventoryBatch> sortBatches(List<InventoryBatch> batches);
}
