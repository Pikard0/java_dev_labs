package com.java.toystore.audit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AuditRevisionListenerTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void revisionUsesAuthenticatedUser() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("alice", "password", List.of()));
        AuditRevisionEntity revision = new AuditRevisionEntity();

        new AuditRevisionListener().newRevision(revision);

        assertThat(revision.getUsername()).isEqualTo("alice");
    }

    @Test
    void revisionFallsBackToSystem() {
        AuditRevisionEntity revision = new AuditRevisionEntity();

        new AuditRevisionListener().newRevision(revision);

        assertThat(revision.getUsername()).isEqualTo("system");
    }

    @Test
    void revisionFallsBackForUnauthenticatedUser() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("alice", "password"));
        AuditRevisionEntity revision = new AuditRevisionEntity();

        new AuditRevisionListener().newRevision(revision);

        assertThat(revision.getUsername()).isEqualTo("system");
    }
}
