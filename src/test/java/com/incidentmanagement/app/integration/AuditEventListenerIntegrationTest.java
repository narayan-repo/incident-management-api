package com.incidentmanagement.app.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import com.incidentmanagement.app.audit.model.AuditAction;
import com.incidentmanagement.app.audit.repository.AuditRepository;
import com.incidentmanagement.app.incident.dto.IncidentCommentRequestDTO;
import com.incidentmanagement.app.incident.dto.IncidentRequestDTO;
import com.incidentmanagement.app.incident.dto.UpdateStatusDTO;
import com.incidentmanagement.app.incident.model.Severity;
import com.incidentmanagement.app.incident.model.Status;
import com.incidentmanagement.app.incident.service.IncidentService;

import jakarta.transaction.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class AuditEventListenerIntegrationTest {

    @Autowired
    private IncidentService incidentService;

    @Autowired
    private AuditRepository auditRepository;

    private Long incidentId;

    @BeforeEach
    void setup() {
        var request = IncidentRequestDTO.builder()
                .title("Checkout API unavailable")
                .description("Users cannot complete checkout.")
                .severity(Severity.HIGH)
                .applicationName("checkout")
                .build();

        incidentId = incidentService.createIncident(request).getId();

    }

    @Test
    void createIncident_persistsAuditRecord() {

        var matchingEvents = auditRepository.findAll().stream()
                .filter(event -> incidentId.equals(event.getIncidentId()))
                .filter(event -> event.getAction() == AuditAction.INCIDENT_CREATED)
                .toList();

        assertEquals(1, matchingEvents.size());
        assertEquals("SYSTEM", matchingEvents.get(0).getActor());
        assertTrue(matchingEvents.get(0).getDetails().contains("Checkout API unavailable"));

    }

    @Test
    void updateIncidentStatus_persistsAuditRecord() {

        incidentService.updateIncidentStatus(incidentId, new UpdateStatusDTO(Status.INPROGRESS));

        var matchingEvents = auditRepository.findAll().stream()
                .filter(event -> incidentId.equals(event.getIncidentId()))
                .filter(event -> event.getAction() == AuditAction.STATUS_CHANGED)
                .toList();

        assertEquals(1, matchingEvents.size());
        assertEquals("SYSTEM", matchingEvents.get(0).getActor());
        assertEquals("Incident status updated from OPEN to INPROGRESS", matchingEvents.get(0).getDetails());
    }

    @Test
    void deleteIncident_persistsAuditRecord() {

        incidentService.deleteIncidentById(incidentId);

        var matchingEvents = auditRepository.findAll().stream()
                .filter(event -> event.getIncidentId().equals(incidentId))
                .filter(event -> event.getAction() == AuditAction.INCIDENT_DELETED)
                .toList();

        assertEquals(1, matchingEvents.size());
        assertEquals("SYSTEM", matchingEvents.get(0).getActor());
        assertTrue(matchingEvents.get(0).getDetails().contains("Incident Checkout API unavailable deleted"));

    }

    @Test
    void addComment_persistsAuditRecord() {

        var commentDto = new IncidentCommentRequestDTO();
        commentDto.setAuthor("testAuthor");
        commentDto.setComment("test comment added");

        var comment = incidentService.addComment(incidentId, commentDto);

        var matchingEvents = auditRepository.findAll().stream()
                .filter(event -> incidentId.equals(event.getIncidentId()))
                .filter(event -> event.getAction() == AuditAction.COMMENT_ADDED)
                .toList();

        assertEquals(1, matchingEvents.size());
        assertEquals("SYSTEM", matchingEvents.get(0).getActor());
        assertEquals("Comment #%d by %s added".formatted(comment.getId(), comment.getAuthor()),
                matchingEvents.get(0).getDetails());

    }

    @Test
    void updateComment_persistsAuditRecord() {

        var commentDto = new IncidentCommentRequestDTO();
        commentDto.setAuthor("testAuthor");
        commentDto.setComment("test comment added");

        var createdComment = incidentService.addComment(incidentId, commentDto);

        var updateDto = new IncidentCommentRequestDTO();
        updateDto.setAuthor("testAuthorChanged");
        updateDto.setComment("test comment changed");

        incidentService.updateComment(incidentId, createdComment.getId(), updateDto);

        var matchingEvents = auditRepository.findAll().stream()
                .filter(event -> event.getIncidentId().equals(incidentId))
                .filter(event -> event.getAction() == AuditAction.COMMENT_UPDATED)
                .toList();

        assertEquals(1, matchingEvents.size());
        assertEquals("SYSTEM", matchingEvents.get(0).getActor());
        assertTrue(matchingEvents.get(0).getDetails()
                .contains("Comment #%d updated (author changed; content changed)".formatted(createdComment.getId())));

    }

    @Test
    void deleteComment_persistsAuditRecord() {
        var commentDto = new IncidentCommentRequestDTO();
        commentDto.setAuthor("testAuthor");
        commentDto.setComment("test comment added");

        var createdComment = incidentService.addComment(incidentId, commentDto);

        incidentService.deleteComment(incidentId, createdComment.getId());

        var matchingEvents = auditRepository.findAll().stream()
                .filter(event -> event.getIncidentId().equals(incidentId))
                .filter(event -> event.getAction() == AuditAction.COMMENT_DELETED)
                .toList();

        assertEquals(1, matchingEvents.size());
        assertEquals("SYSTEM", matchingEvents.get(0).getActor());
        assertEquals(
                "Comment #%d by %s deleted".formatted(createdComment.getId(), createdComment.getAuthor()),
                matchingEvents.get(0).getDetails());

    }

}
