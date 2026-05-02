package com.battery.passport.service;

import com.battery.passport.domain.batch.Batch;
import com.battery.passport.repository.BatchRepository;
import com.battery.passport.service.dto.CreateBatchRequest;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BatchServiceTest {

    @Mock
    private BatchRepository batchRepository;

    @InjectMocks
    private BatchService batchService;

    @Test
    void create_shouldSaveNewBatch() {
        when(batchRepository.existsByName("BATCH-001")).thenReturn(false);
        when(batchRepository.save(any(Batch.class))).thenAnswer(inv -> {
            Batch b = inv.getArgument(0);
            b.setId(1L);
            return b;
        });

        Batch result = batchService.create(new CreateBatchRequest("BATCH-001", "测试来源", "正常"));

        assertNotNull(result);
        assertEquals("BATCH-001", result.getName());
        assertFalse(result.isFrozen());
        verify(batchRepository).save(any(Batch.class));
    }

    @Test
    void create_shouldThrowIfNameExists() {
        when(batchRepository.existsByName("BATCH-001")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> batchService.create(new CreateBatchRequest("BATCH-001", "来源", null)));
    }

    @Test
    void freeze_shouldSetFrozenAndRiskTag() {
        Batch batch = new Batch();
        batch.setId(1L);
        batch.setName("BATCH-001");
        batch.setFrozen(false);

        when(batchRepository.findById(1L)).thenReturn(Optional.of(batch));
        when(batchRepository.save(any(Batch.class))).thenAnswer(inv -> inv.getArgument(0));

        batchService.freeze(1L, "异常温升");

        assertTrue(batch.isFrozen());
        assertEquals("异常温升", batch.getFrozenReason());
        assertEquals("高风险", batch.getRiskTag());
    }

    @Test
    void getById_shouldThrowIfNotFound() {
        when(batchRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
                () -> batchService.getById(999L));
    }
}
