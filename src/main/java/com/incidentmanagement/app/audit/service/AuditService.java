package com.incidentmanagement.app.audit.service;

import java.time.LocalDateTime;

import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;

import com.incidentmanagement.app.audit.model.AuditAction;
import com.incidentmanagement.app.audit.model.AuditEvent;
import com.incidentmanagement.app.audit.repository.AuditRepository;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuditService {

    private final AuditRepository auditRepository;

    @Transactional
    public void createAudit(Long incidentId, AuditAction action, String correlationId, String details) {
        AuditEvent event = AuditEvent.builder()
                .incidentId(incidentId)
                .actor("admin")
                .action(action)
                .correlationId(correlationId)
                .timestamp(LocalDateTime.now())
                .details(details)
                .build();

        auditRepository.save(event);
    }

}
