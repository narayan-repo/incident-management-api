package com.incidentmanagement.app.incident.specs;

import org.springframework.data.jpa.domain.Specification;

import com.incidentmanagement.app.incident.model.Incident;
import com.incidentmanagement.app.incident.model.Severity;
import com.incidentmanagement.app.incident.model.Status;

public class IncidentSpecifications {

    public static Specification<Incident> hasStatus(Status status) {
        return (root, query, cb) -> {
            return cb.equal(root.get("status"), status);
        };
    }

    public static Specification<Incident> hasSeverity(Severity severity) {
        return (root, query, cb) -> {
            return cb.equal(root.get("severity"), severity);
        };
    }

    public static Specification<Incident> titleLike(String title) {
        return ((root, query, cb) -> cb.like(
                cb.lower(root.get("title")),
                "%" + title.toLowerCase() + "%"));
    }

    public static Specification<Incident> applicationNameLike(String applicationName) {
        return (root, query, cb) -> cb.like(
                cb.lower(root.get("applicationName")),
                "%" + applicationName.toLowerCase() + "%");
    }

}
