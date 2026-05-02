package com.battery.passport.service;

import com.battery.passport.domain.audit.LifecycleEvent;
import com.battery.passport.domain.battery.BatteryPack;
import com.battery.passport.domain.battery.BatteryStatus;
import com.battery.passport.domain.batch.Batch;
import com.battery.passport.domain.passport.DigitalPassport;
import com.battery.passport.repository.BatteryPackRepository;
import com.battery.passport.service.dto.CreateBatteryRequest;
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
class BatteryServiceTest {

    @Mock
    private BatteryPackRepository batteryRepository;
    @Mock
    private BatchService batchService;
    @Mock
    private PassportService passportService;
    @Mock
    private AuditService auditService;

    @InjectMocks
    private BatteryService batteryService;

    @Test
    void create_shouldRegisterBatteryAndCreatePassport() {
        Batch batch = new Batch();
        batch.setId(1L);
        batch.setFrozen(false);

        when(batchService.getById(1L)).thenReturn(batch);
        when(batteryRepository.findByCode("BAT-001")).thenReturn(Optional.empty());
        when(batteryRepository.save(any(BatteryPack.class))).thenAnswer(inv -> {
            BatteryPack b = inv.getArgument(0);
            b.setId(1L);
            return b;
        });
        when(auditService.record(any(), any(), any(), any())).thenReturn(new LifecycleEvent());
        when(passportService.createForBattery(any())).thenReturn(new DigitalPassport());

        BatteryPack result = batteryService.create(
                new CreateBatteryRequest("BAT-001", "QR-001", "测试", 1L, "LFP-355Ah", 355.0, "良好"));

        assertNotNull(result);
        assertEquals("BAT-001", result.getCode());
        assertEquals(BatteryStatus.ADMITTED, result.getStatus());
        verify(passportService).createForBattery(any());
        verify(auditService).record(any(), any(), any(), any());
    }

    @Test
    void create_shouldThrowIfBatchFrozen() {
        Batch batch = new Batch();
        batch.setId(1L);
        batch.setFrozen(true);

        when(batchService.getById(1L)).thenReturn(batch);
        when(batteryRepository.findByCode("BAT-001")).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
                () -> batteryService.create(
                        new CreateBatteryRequest("BAT-001", null, null, 1L, null, null, null)));
    }

    @Test
    void create_shouldThrowIfCodeExists() {
        when(batteryRepository.findByCode("BAT-001"))
                .thenReturn(Optional.of(new BatteryPack()));

        assertThrows(IllegalArgumentException.class,
                () -> batteryService.create(
                        new CreateBatteryRequest("BAT-001", null, null, 1L, null, null, null)));
    }
}
