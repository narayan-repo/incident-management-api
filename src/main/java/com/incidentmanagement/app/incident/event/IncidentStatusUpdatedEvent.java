package com.incidentmanagement.app.incident.event;

import com.incidentmanagement.app.incident.model.Status;

public record IncidentStatusUpdatedEvent(
    Long incidentId,
    String correlationId,
    Status previousStatus,
    Status updatedStatus    
) {}
