package com.arzuro.pos.audit.service;

import com.arzuro.pos.audit.dto.AuditLogResponse;
import com.arzuro.pos.audit.entity.AuditLog;
import com.arzuro.pos.audit.repository.AuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuditService {
    private final AuditLogRepository repository;

    public AuditService(AuditLogRepository repository) {
        this.repository = repository;
    }

    /**
     * Audit events must be written in the business transaction that caused them.
     * If the business operation rolls back, its audit event rolls back too.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void record(String actor, String action, String target, String detail, String kind) {
        AuditLog log = new AuditLog();
        log.setActor(normalize(actor, "system", 80));
        log.setAction(normalize(action, "UNKNOWN_ACTION", 100));
        log.setTarget(normalize(target, "n/a", 150));
        log.setDetail(truncate(detail, 1000));
        log.setKind(normalize(kind, "general", 30));
        repository.save(log);
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> recent() {
        return repository.findTop200ByOrderByCreatedAtDesc()
                .stream().map(AuditLogResponse::from).toList();
    }

    private static String normalize(String value, String fallback, int maxLength) {
        String normalized = value == null || value.isBlank() ? fallback : value.trim();
        return truncate(normalized, maxLength);
    }

    private static String truncate(String value, int maxLength) {
        if (value == null) return null;
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
