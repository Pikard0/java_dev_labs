package com.java.toystore.idempotency;

import com.java.toystore.domain.dto.OrderResponse;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

@Service
public class IdempotencyService {

    private final Map<IdempotencyKey, OrderResponse> responses = new HashMap<>();

    public synchronized OrderResponse execute(String username, String key, Supplier<OrderResponse> action) {
        if (key == null || key.isBlank()) {
            return action.get();
        }

        IdempotencyKey idempotencyKey = new IdempotencyKey(username, key);
        OrderResponse existing = responses.get(idempotencyKey);
        if (existing != null) {
            return existing;
        }

        OrderResponse created = action.get();
        responses.put(idempotencyKey, created);
        return created;
    }

    int storedResponses() {
        return responses.size();
    }

    private record IdempotencyKey(String username, String key) {
    }
}
