package com.luisandro.InventoryManagement.repository;

import com.luisandro.InventoryManagement.model.IdempotencyRecord;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IdempotencyRecordRepository extends JpaRepository<IdempotencyRecord, Long> {

    Optional<IdempotencyRecord> findByActorAndIdempotencyKeyAndHttpMethodAndRequestPath(
            String actor,
            String idempotencyKey,
            String httpMethod,
            String requestPath
    );
}
