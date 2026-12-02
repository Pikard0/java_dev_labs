package com.java.toystore.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.security.access.AccessDeniedException;
import com.java.toystore.interservice.PriceLookupNotFoundException;
import com.java.toystore.interservice.PriceLookupUnavailableException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handlesIllegalArgumentException_asBadRequest() {
        ResponseEntity<ApplicationErrorResponse> response =
                handler.handle(new IllegalArgumentException("bad input"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("bad input", response.getBody().getMessage());
    }

    @Test
    void handlesAccessDeniedException_asForbidden() {
        ResponseEntity<ApplicationErrorResponse> response =
                handler.handle(new AccessDeniedException("not allowed"));

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("not allowed", response.getBody().getMessage());
    }

    @Test
    void handlesToyNotFoundException_asNotFound() {
        ResponseEntity<ApplicationErrorResponse> response =
                handler.handle(new ToyNotFoundException(42));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Toy not found: 42", response.getBody().getMessage());
    }

    @Test
    void handlesOrderNotFoundException_asNotFound() {
        ResponseEntity<ApplicationErrorResponse> response =
                handler.handle(new OrderNotFoundException(7));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Order not found: 7", response.getBody().getMessage());
    }

    @Test
    void handlesInsufficientStockException_asNotFound() {
        ResponseEntity<ApplicationErrorResponse> response =
                handler.handle(new InsufficientStockException(1, 5, 2));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertThat(response.getBody().getMessage())
                .contains("requested 5")
                .contains("available 2");
    }

    @Test
    void handlesTaskRejectedException_asServiceUnavailable() {
        ResponseEntity<ApplicationErrorResponse> response =
                handler.handle(new TaskRejectedException("executor queue is full"));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertNotNull(response.getBody());
        assertThat(response.getBody().getMessage()).contains("Please try again later");
    }

    @Test
    void handlesPriceLookupNotFound_asNotFound() {
        ResponseEntity<ApplicationErrorResponse> response =
                handler.handle(new PriceLookupNotFoundException(9));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertThat(response.getBody().getMessage()).contains("Price was not found");
    }

    @Test
    void handlesPriceLookupUnavailable_asServiceUnavailable() {
        ResponseEntity<ApplicationErrorResponse> response =
                handler.handle(new PriceLookupUnavailableException("catalog is down", new RuntimeException()));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertThat(response.getBody().getMessage()).isEqualTo("catalog is down");
    }
}
