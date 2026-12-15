package com.incidentmanagement.app.audit.specs;

import org.springframework.data.jpa.domain.Specification;

import com.incidentmanagement.app.audit.model.AuditAction;
import com.incidentmanagement.app.audit.model.AuditEvent;

public class AuditSpecifications {

    public static Specification<AuditEvent> hasIncidentId(Long incidentId) {
        return (root, query, cb) -> {
            return cb.equal(root.get("incidentId"), incidentId);
        };
    }

    public static Specification<AuditEvent> hasAction(AuditAction action) {
        return (root, query, cb) -> {
            return cb.equal(root.get("action"), action);
        };
    }

    public static Specification<AuditEvent> hasDetailsLike(String details) {
        return (root, query, cb) -> {
            return cb.like(cb.lower(root.get("details")), "%" + details.toLowerCase() + "%");
        };
    }
    
}
