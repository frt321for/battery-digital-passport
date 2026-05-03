package com.battery.passport.repository;

import com.battery.passport.domain.batch.Batch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BatchRepository extends JpaRepository<Batch, Long> {

    Optional<Batch> findByName(String name);

    boolean existsByName(String name);

    long countByFrozen(boolean frozen);
}
