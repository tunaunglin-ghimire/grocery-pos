package com.arzuro.pos.audit.dto;

import com.arzuro.pos.audit.entity.AuditLog;

import java.time.LocalDateTime;

public record  AuditLogResponse(
        Long id,
        String actor,
        String action,
        String target,
        String detail,
        String kind,
        LocalDateTime createdAt
) {
    public static AuditLogResponse from(AuditLog log) {
        return new AuditLogResponse(
                log.getId(), log.getActor(), log.getAction(), log.getTarget(),
                log.getDetail(), log.getKind(), log.getCreatedAt()
        );
    }
}
