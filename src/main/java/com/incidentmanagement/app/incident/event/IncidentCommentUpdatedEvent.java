package com.incidentmanagement.app.incident.event;

public record IncidentCommentUpdatedEvent(
		Long incidentId,
		Long commentId,
		Boolean commentChanged,
		Boolean authorChanged,
		String correlationId) {}
