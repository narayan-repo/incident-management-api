package com.incidentmanagement.app.audit.listener;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.incidentmanagement.app.audit.model.AuditAction;
import com.incidentmanagement.app.audit.service.AuditService;
import com.incidentmanagement.app.incident.event.IncidentCommentAddedEvent;
import com.incidentmanagement.app.incident.event.IncidentCommentDeletedEvent;
import com.incidentmanagement.app.incident.event.IncidentCommentUpdatedEvent;
import com.incidentmanagement.app.incident.event.IncidentCreatedEvent;
import com.incidentmanagement.app.incident.event.IncidentDeletedEvent;
import com.incidentmanagement.app.incident.event.IncidentStatusUpdatedEvent;

import lombok.AllArgsConstructor;

@Component
@AllArgsConstructor
public class AuditEventListener {

	private final AuditService auditService;

	@EventListener
	public void onIncidentCreated(IncidentCreatedEvent event) {

		String details = "Incident '%s' created (application=%s, severity=%s, status=%s)".formatted(
				event.title(),
				event.applicationName(),
				event.severity(),
				event.status());

		auditService.createAudit(
				event.incidentId(),
				AuditAction.INCIDENT_CREATED,
				event.correlationId(),
				details);

	}

	@EventListener
	public void onIncidentStatusUpdate(IncidentStatusUpdatedEvent event) {

		String details = "Incident status updated from %s to %s".formatted(
				event.previousStatus(),
				event.updatedStatus());

		auditService.createAudit(
				event.incidentId(),
				AuditAction.STATUS_CHANGED,
				event.correlationId(),
				details);
	}

	@EventListener
	public void onIncidentDeleted(IncidentDeletedEvent event) {

		String details = "Incident %s deleted (application=%s, severity=%s, status=%s)".formatted(
				event.title(),
				event.applicationName(),
				event.severity(),
				event.status());

		auditService.createAudit(
				event.incidentId(),
				AuditAction.INCIDENT_DELETED,
				event.correlationId(),
				details);

	}

	@EventListener
	public void onCommentAdded(IncidentCommentAddedEvent event) {

		String details = "Comment #%d by %s added".formatted(event.commentId(), event.author());

		auditService.createAudit(
				event.incidentId(),
				AuditAction.COMMENT_ADDED,
				event.correlationId(),
				details);
	}

	@EventListener
	public void onCommentUpdated(IncidentCommentUpdatedEvent event) {

		String details = null;

		if (event.authorChanged() && event.commentChanged()) {
			details = "Comment #%d updated (author changed; content changed)".formatted(
					event.commentId());
		} else if (event.commentChanged()) {
			details = "Comment #%d updated (content changed)".formatted(event.commentId());
		} else if (event.authorChanged()) {
			details = "Comment #%d updated (author changed)".formatted(event.commentId());
		}

		auditService.createAudit(
				event.incidentId(),
				AuditAction.COMMENT_UPDATED,
				event.correlationId(),
				details);
	}

	@EventListener
	public void onCommentDeleted(IncidentCommentDeletedEvent event) {

		String details = "Comment #%d by %s deleted".formatted(event.commentId(), event.author());

		auditService.createAudit(
				event.incidentId(),
				AuditAction.COMMENT_DELETED,
				event.correlationId(),
				details);
	}
}
