package com.luisandro.InventoryManagement.service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Service;

@Service
public class RateLimitService {

    private final ConcurrentMap<String, WindowCounter> counters = new ConcurrentHashMap<>();

    public boolean tryConsume(String key, int capacity, Duration window) {
        Instant now = Instant.now();
        WindowCounter counter = counters.compute(key, (ignored, current) -> {
            if (current == null || current.expiresAt.isBefore(now)) {
                return new WindowCounter(new AtomicInteger(1), now.plus(window));
            }
            current.count.incrementAndGet();
            return current;
        });
        return counter.count.get() <= capacity;
    }

    private record WindowCounter(AtomicInteger count, Instant expiresAt) {
    }
}
