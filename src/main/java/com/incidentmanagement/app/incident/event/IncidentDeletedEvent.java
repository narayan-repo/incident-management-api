package com.incidentmanagement.app.incident.event;

import com.incidentmanagement.app.incident.model.Severity;
import com.incidentmanagement.app.incident.model.Status;

public record IncidentDeletedEvent(
        Long incidentId,
        String title,
        String applicationName,
        Severity severity,
        Status status,
        String correlationId) {
}
