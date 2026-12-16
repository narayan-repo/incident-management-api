package com.incidentmanagement.app.incident.event;

public record IncidentCommentAddedEvent(
    Long incidentId,
    Long commentId,
    String author,
    String correlationId
) {}
