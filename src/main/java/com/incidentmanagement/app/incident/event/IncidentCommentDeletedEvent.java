package com.incidentmanagement.app.incident.event;

public record IncidentCommentDeletedEvent(
    Long incidentId,
    Long commentId,
    String author,
    String correlationId
) {}
