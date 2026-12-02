package com.java.toystore.audit;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.RevisionType;
import org.hibernate.envers.query.AuditEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/audit")
@RequiredArgsConstructor
public class AuditHistoryController {

    private final EntityManager entityManager;

    @GetMapping("/{entity}/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<AuditEntry> history(@PathVariable String entity, @PathVariable Integer id) {
        Class<?> entityType = switch (entity) {
            case "toys" -> com.java.toystore.domain.model.Toy.class;
            case "orders" -> com.java.toystore.domain.model.Order.class;
            case "order-items" -> com.java.toystore.domain.model.OrderItem.class;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown audited entity");
        };

        var reader = AuditReaderFactory.get(entityManager);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = reader.createQuery()
                .forRevisionsOfEntity(entityType, false, true)
                .add(AuditEntity.id().eq(id))
                .addOrder(AuditEntity.revisionNumber().asc())
                .getResultList();
        List<AuditEntry> result = new ArrayList<>();
        for (Object[] row : rows) {
            AuditRevisionEntity revision = (AuditRevisionEntity) row[1];
            result.add(new AuditEntry(
                    revision.getId(),
                    Instant.ofEpochMilli(revision.getTimestamp()),
                    revision.getUsername(),
                    ((RevisionType) row[2]).name(),
                    snapshot(row[0])));
        }
        return result;
    }

    private Map<String, Object> snapshot(Object entity) {
        Map<String, Object> result = new LinkedHashMap<>();
        Class<?> type = entity.getClass();
        while (type != null && type != Object.class) {
            for (Field field : type.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(field.getModifiers())
                        || java.util.Collection.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object value = field.get(entity);
                    if (value == null || isSimple(field.getType())) {
                        result.putIfAbsent(field.getName(), value);
                    }
                } catch (IllegalAccessException ignored) {
                    // A snapshot should not make the history endpoint fail.
                }
            }
            type = type.getSuperclass();
        }
        return result;
    }

    private boolean isSimple(Class<?> type) {
        return type.isPrimitive() || type.isEnum() || type.getName().startsWith("java.")
                || Number.class.isAssignableFrom(type) || Boolean.class == type || String.class == type;
    }

    public record AuditEntry(
            Number revision,
            Instant revisionAt,
            String username,
            String revisionType,
            Map<String, Object> snapshot
    ) {
    }
}
