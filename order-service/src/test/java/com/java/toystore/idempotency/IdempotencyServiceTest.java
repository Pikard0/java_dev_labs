package com.java.toystore.idempotency;

import com.java.toystore.domain.dto.OrderResponse;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IdempotencyServiceTest {

    private final IdempotencyService service = new IdempotencyService();

    @Test
    void sameUserAndKeyReturnStoredResponseWithoutSecondExecution() {
        AtomicInteger executions = new AtomicInteger();
        OrderResponse first = new OrderResponse();

        OrderResponse firstResult = service.execute("alice", "request-1", () -> {
            executions.incrementAndGet();
            return first;
        });
        OrderResponse secondResult = service.execute("alice", "request-1", () -> {
            executions.incrementAndGet();
            return new OrderResponse();
        });

        assertThat(firstResult).isSameAs(secondResult).isSameAs(first);
        assertThat(executions).hasValue(1);
    }

    @Test
    void sameKeyFromDifferentUsersIsProcessedSeparately() {
        AtomicInteger executions = new AtomicInteger();

        service.execute("alice", "request-1", () -> {
            executions.incrementAndGet();
            return new OrderResponse();
        });
        service.execute("bob", "request-1", () -> {
            executions.incrementAndGet();
            return new OrderResponse();
        });

        assertThat(executions).hasValue(2);
    }

    @Test
    void failedRequestIsNotStoredAndCanBeRetried() {
        AtomicInteger executions = new AtomicInteger();

        assertThatThrownBy(() -> service.execute("alice", "request-1", () -> {
            executions.incrementAndGet();
            throw new IllegalStateException("temporary failure");
        })).isInstanceOf(IllegalStateException.class);

        service.execute("alice", "request-1", () -> {
            executions.incrementAndGet();
            return new OrderResponse();
        });

        assertThat(executions).hasValue(2);
    }
}
