package com.incidentmanagement.app.audit.controller;

import org.springframework.web.bind.annotation.RestController;

import com.incidentmanagement.app.audit.model.AuditAction;
import com.incidentmanagement.app.audit.model.AuditEvent;
import com.incidentmanagement.app.audit.service.AuditService;

import lombok.AllArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@AllArgsConstructor
public class AuditController {

    private final AuditService auditService;

    @GetMapping("/incidents/{id}/history")
    public ResponseEntity<Page<AuditEvent>> getIncidentHistory(@PathVariable Long id,
            @RequestParam(required = false) AuditAction action,
            @RequestParam(required = false) String details,
            @PageableDefault(sort = { "timestamp", "id" }, direction = Direction.DESC) Pageable pageable) {
        return ResponseEntity.status(200).body(auditService.getIncidentHistory(id, action, details, pageable));
    }

}
