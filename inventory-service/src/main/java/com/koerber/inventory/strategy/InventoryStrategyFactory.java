package com.koerber.inventory.strategy;

import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class InventoryStrategyFactory {

    private final Map<String, BatchSelectionStrategy> strategies;

    public InventoryStrategyFactory(Map<String, BatchSelectionStrategy> strategies) {
        this.strategies = strategies;
    }

    public BatchSelectionStrategy getStrategy(String strategyName) {
        BatchSelectionStrategy strategy = strategies.get(strategyName);
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown strategy: " + strategyName);
        }
        return strategy;
    }
}
