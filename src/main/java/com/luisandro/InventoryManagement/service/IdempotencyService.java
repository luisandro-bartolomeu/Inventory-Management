package com.luisandro.InventoryManagement.service;

import com.luisandro.InventoryManagement.model.IdempotencyRecord;
import com.luisandro.InventoryManagement.repository.IdempotencyRecordRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private final IdempotencyRecordRepository repository;

    public Optional<IdempotencyRecord> find(String actor, String key, String method, String path) {
        return repository.findByActorAndIdempotencyKeyAndHttpMethodAndRequestPath(actor, key, method, path);
    }

    public void save(IdempotencyRecord record) {
        repository.save(record);
    }
}
