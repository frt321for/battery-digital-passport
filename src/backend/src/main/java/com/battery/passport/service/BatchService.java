package com.battery.passport.service;

import com.battery.passport.domain.batch.Batch;
import com.battery.passport.repository.BatchRepository;
import com.battery.passport.service.dto.CreateBatchRequest;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BatchService {

    private final BatchRepository batchRepository;

    public BatchService(BatchRepository batchRepository) {
        this.batchRepository = batchRepository;
    }

    public Batch create(CreateBatchRequest req) {
        if (batchRepository.existsByName(req.name())) {
            throw new IllegalArgumentException("批次编号已存在: " + req.name());
        }
        Batch batch = new Batch();
        batch.setName(req.name());
        batch.setSource(req.source());
        batch.setRiskTag(req.riskTag());
        return batchRepository.save(batch);
    }

    @Transactional(readOnly = true)
    public Batch getById(Long id) {
        return batchRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("批次不存在: " + id));
    }

    @Transactional(readOnly = true)
    public Page<Batch> list(Pageable pageable) {
        return batchRepository.findAll(pageable);
    }

    public void freeze(Long id, String reason) {
        Batch batch = getById(id);
        batch.setFrozen(true);
        batch.setFrozenReason(reason);
        batch.setRiskTag("高风险");
        batchRepository.save(batch);
    }

    public void unfreeze(Long id) {
        Batch batch = getById(id);
        batch.setFrozen(false);
        batch.setFrozenReason(null);
        batchRepository.save(batch);
    }
}
