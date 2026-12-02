package com.java.toystore.audit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AuditingConfigurationTest {

    private final AuditingConfiguration configuration = new AuditingConfiguration();

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void auditorComesFromSecurityContext() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("alice", "password", List.of()));

        assertThat(configuration.auditorAware().getCurrentAuditor()).contains("alice");
    }

    @Test
    void missingUserUsesSystemAuditor() {
        assertThat(configuration.auditorAware().getCurrentAuditor()).contains("system");
    }
}
