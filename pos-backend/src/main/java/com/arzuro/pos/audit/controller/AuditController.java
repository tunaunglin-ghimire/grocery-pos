package com.arzuro.pos.audit.controller;

import com.arzuro.pos.audit.dto.AuditLogResponse;
import com.arzuro.pos.audit.service.AuditService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/activity")
@PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
public class AuditController {
    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    public List<AuditLogResponse> recent() {
        return auditService.recent();
    }
}
