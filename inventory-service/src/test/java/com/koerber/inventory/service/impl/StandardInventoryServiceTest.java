package com.koerber.inventory.service.impl;

import com.koerber.inventory.model.InventoryBatch;
import com.koerber.inventory.repository.InventoryRepository;
import com.koerber.inventory.strategy.BatchSelectionStrategy;
import com.koerber.inventory.strategy.InventoryStrategyFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StandardInventoryServiceTest {

    @Mock
    private InventoryRepository repository;

    @Mock
    private InventoryStrategyFactory strategyFactory;

    @Mock
    private BatchSelectionStrategy strategy;

    @InjectMocks
    private StandardInventoryService service;

    private Long productId = 1001L;

    @BeforeEach
    void setUp() {
    }

    @Test
    void testGetInventory() {
        InventoryBatch batch1 = InventoryBatch.builder().batchId(1L).productId(productId).quantity(10)
                .expiryDate(LocalDate.now().plusDays(10)).build();
        InventoryBatch batch2 = InventoryBatch.builder().batchId(2L).productId(productId).quantity(20)
                .expiryDate(LocalDate.now().plusDays(5)).build();
        List<InventoryBatch> batches = Arrays.asList(batch1, batch2);

        when(repository.findByProductId(productId)).thenReturn(batches);
        when(strategyFactory.getStrategy(anyString())).thenReturn(strategy);
        when(strategy.sortBatches(batches)).thenReturn(Arrays.asList(batch2, batch1));

        List<InventoryBatch> result = service.getInventory(productId);

        assertEquals(2, result.size());
        assertEquals(2L, result.get(0).getBatchId());
        verify(repository).findByProductId(productId);
        verify(strategyFactory).getStrategy("expiryDateStrategy");
        verify(strategy).sortBatches(batches);
    }

    @Test
    void testUpdateInventory_SufficientStock() {
        InventoryBatch batch1 = InventoryBatch.builder().batchId(1L).productId(productId).quantity(10)
                .expiryDate(LocalDate.now().plusDays(5)).build();
        InventoryBatch batch2 = InventoryBatch.builder().batchId(2L).productId(productId).quantity(20)
                .expiryDate(LocalDate.now().plusDays(10)).build();
        List<InventoryBatch> batches = Arrays.asList(batch1, batch2);

        when(repository.findByProductId(productId)).thenReturn(batches);
        when(strategyFactory.getStrategy(anyString())).thenReturn(strategy);
        when(strategy.sortBatches(batches)).thenReturn(batches);

        service.updateInventory(productId, 15);

        assertEquals(0, batch1.getQuantity());
        assertEquals(15, batch2.getQuantity());
        verify(repository, times(2)).save(any(InventoryBatch.class));
    }

    @Test
    void testUpdateInventory_InsufficientStock() {
        InventoryBatch batch1 = InventoryBatch.builder().batchId(1L).productId(productId).quantity(10)
                .expiryDate(LocalDate.now().plusDays(5)).build();
        List<InventoryBatch> batches = Collections.singletonList(batch1);

        when(repository.findByProductId(productId)).thenReturn(batches);
        when(strategyFactory.getStrategy(anyString())).thenReturn(strategy);
        when(strategy.sortBatches(batches)).thenReturn(batches);

        assertThrows(RuntimeException.class, () -> service.updateInventory(productId, 15));

        assertEquals(0, batch1.getQuantity());
    }
}
