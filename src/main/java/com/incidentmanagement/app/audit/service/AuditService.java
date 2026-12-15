package com.incidentmanagement.app.audit.service;

import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.incidentmanagement.app.audit.model.AuditAction;
import com.incidentmanagement.app.audit.model.AuditEvent;
import com.incidentmanagement.app.audit.repository.AuditRepository;
import com.incidentmanagement.app.audit.specs.AuditSpecifications;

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
                .actor("SYSTEM")
                .action(action)
                .correlationId(correlationId)
                .timestamp(LocalDateTime.now())
                .details(details)
                .build();

        auditRepository.save(event);
    }

    public Page<AuditEvent> getIncidentHistory(Long incidentId, AuditAction action, String details, Pageable pageable) {

        Specification<AuditEvent> specs = AuditSpecifications.hasIncidentId(incidentId);

        if(action != null) {
            specs = specs.and(AuditSpecifications.hasAction(action));
        }
        if(details != null && !details.isBlank()) {
            specs = specs.and(AuditSpecifications.hasDetailsLike(details));
        }

        return auditRepository.findAll(specs, pageable);
    }

}
