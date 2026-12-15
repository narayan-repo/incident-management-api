package com.incidentmanagement.app.incident.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.incidentmanagement.app.audit.model.AuditAction;
import com.incidentmanagement.app.audit.service.AuditService;
import com.incidentmanagement.app.incident.dto.IncidentRequestDTO;
import com.incidentmanagement.app.incident.dto.IncidentResponseDTO;
import com.incidentmanagement.app.incident.dto.UpdateStatusDTO;
import com.incidentmanagement.app.incident.exception.IncidentNotFoundException;
import com.incidentmanagement.app.incident.exception.InvalidStatusStateException;
import com.incidentmanagement.app.incident.model.Incident;
import com.incidentmanagement.app.incident.model.IncidentComment;
import com.incidentmanagement.app.incident.model.Severity;
import com.incidentmanagement.app.incident.model.Status;
import com.incidentmanagement.app.incident.repository.IncidentRepository;

@ExtendWith(MockitoExtension.class)
public class IncidentServiceTest {

    @Mock
    private IncidentRepository incidentRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private IncidentService incidentService;

    private Incident mockIncident;

    private IncidentComment mockComment;

    private final Long incidentId = 1L;

    @BeforeEach
    void setUp() {

        mockIncident = new Incident();
        mockIncident.setId(incidentId);
        mockIncident.setApplicationName("FORGEROCK");
        mockIncident.setDescription("Users hitting 504 Gateway Timeout errors when logging in via ForgeRock SSO.");
        mockIncident.setTitle("SSO login timeout on production portal");

        mockComment = new IncidentComment();
        mockComment.setAuthor("alice");
        mockComment.setComment("Investigating load balancer logs and upstream ForgeRock node latency.");
        mockIncident.addComment(mockComment);

        mockIncident.setStatus(Status.OPEN);
        mockIncident.setSeverity(Severity.HIGH);
        mockIncident.setCreatedDate(LocalDateTime.of(2000, 1, 1, 0, 0));
        mockIncident.setUpdatedDate(LocalDateTime.of(2000, 1, 1, 0, 0));

    }

    @Test
    void createIncident_setsInitialStatusDatesAndAuditEvent() {

        IncidentRequestDTO requestDTO = IncidentRequestDTO.builder()
                .title(mockIncident.getTitle())
                .applicationName(mockIncident.getApplicationName())
                .description(mockIncident.getDescription())
                .severity(mockIncident.getSeverity())
                .build();

        when(incidentRepository.save(any(Incident.class))).thenAnswer(call -> {
            Incident incident = call.getArgument(0);
            incident.setId(incidentId);
            return incident;
        });

        IncidentResponseDTO incident = incidentService.createIncident(requestDTO);

        verify(incidentRepository).save(any(Incident.class));

        assertNotNull(incident.getCreatedDate());
        assertNotNull(incident.getUpdatedDate());
        assertEquals(Status.OPEN, incident.getStatus());
        assertNotNull(incident.getId());

        verify(auditService, times(1)).createAudit(
                eq(incidentId),
                eq(AuditAction.INCIDENT_CREATED),
                eq(""),
                contains(mockIncident.getTitle()));
    }

    @Test
    void getIncidentById_whenFound_returnsMappedResponse() {

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(mockIncident));

        IncidentResponseDTO result = incidentService.getIncidentById(incidentId);

        verify(incidentRepository).findById(anyLong());

        assertEquals(incidentId, result.getId());
        assertEquals(mockIncident.getTitle(), result.getTitle());
        assertEquals(mockIncident.getDescription(), result.getDescription());
        assertEquals(mockIncident.getSeverity(), result.getSeverity());
        assertEquals(mockIncident.getStatus(), result.getStatus());
        assertEquals(mockIncident.getApplicationName(), result.getApplicationName());
        assertEquals(mockIncident.getCreatedDate(), result.getCreatedDate());
        assertEquals(mockIncident.getUpdatedDate(), result.getUpdatedDate());
        assertEquals(mockComment.getComment(), result.getComments().get(0).getComment());
        assertEquals(1, result.getComments().size());

    }

    @Test
    void getIncidentById_whenMissing_throwsNotFound() {

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.empty());

        assertThrows(IncidentNotFoundException.class, () -> incidentService.getIncidentById(incidentId));

        verify(incidentRepository).findById(anyLong());
    }

    @Test
    void deleteIncidentById_whenIncidentExists_deletesAndCreatesAudit() {

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(mockIncident));
        incidentService.deleteIncidentById(incidentId);

        verify(incidentRepository).findById(anyLong());
        verify(incidentRepository).delete(any(Incident.class));
        verify(auditService).createAudit(
                anyLong(),
                eq(AuditAction.INCIDENT_DELETED),
                anyString(),
                contains(mockIncident.getTitle()));
    }

    @Test
    void deleteIncidentById_whenIncidentNotExists_throwsNotFound() {

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.empty());

        assertThrows(IncidentNotFoundException.class, () -> incidentService.deleteIncidentById(incidentId));

        verify(incidentRepository).findById(anyLong());
        verifyNoInteractions(auditService);
        verify(incidentRepository, never()).delete(any(Incident.class));
    }

    @Test
    void updateIncidentStatus_openToResolved_throwsException() {

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(mockIncident));

        InvalidStatusStateException exception = assertThrows(
                InvalidStatusStateException.class,
                () -> incidentService.updateIncidentStatus(incidentId, new UpdateStatusDTO(Status.RESOLVED)));

        verify(incidentRepository).findById(anyLong());
        assertEquals("Incident status cannot be changed from OPEN->RESOLVED", exception.getMessage());
        verify(incidentRepository, never()).save(any());

    }

    @Test
    void updateIncidentStatus_inprogressToOpen_throwsException() {

        mockIncident.setStatus(Status.INPROGRESS);

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(mockIncident));

        InvalidStatusStateException exception = assertThrows(InvalidStatusStateException.class, () -> {
            incidentService.updateIncidentStatus(incidentId, new UpdateStatusDTO(Status.OPEN));
        });

        verify(incidentRepository).findById(anyLong());
        assertEquals("Incident status cannot be changed from INPROGRESS->OPEN", exception.getMessage());
        verify(incidentRepository, never()).save(any());

    }

    @Test
    void updateIncidentStatus_resolvedToAny_throwsException() {

        mockIncident.setStatus(Status.RESOLVED);

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(mockIncident));

        InvalidStatusStateException exception = assertThrows(InvalidStatusStateException.class, () -> {
            incidentService.updateIncidentStatus(incidentId, new UpdateStatusDTO(Status.OPEN));
        });

        verify(incidentRepository).findById(anyLong());
        assertEquals("Incident status cannot be changed from RESOLVED->OPEN", exception.getMessage());
        verify(incidentRepository, never()).save(any());

    }

    @Test
    void updateIncidentStatus_toSameStatus_throwsException() {
        Long incidentId = 1L;

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(mockIncident));

        InvalidStatusStateException exception = assertThrows(InvalidStatusStateException.class, () -> {
            incidentService.updateIncidentStatus(incidentId, new UpdateStatusDTO(Status.OPEN));
        });

        verify(incidentRepository).findById(anyLong());
        assertEquals("Incident status is already " + Status.OPEN, exception.getMessage());
        verify(incidentRepository, never()).save(any());
    }

    @Test
    void updateIncidentStatus_openToInProgress_updatesStatusAndDate() {

        LocalDateTime oldUpdatedDate = mockIncident.getUpdatedDate();

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(mockIncident));
        when(incidentRepository.save(any(Incident.class))).thenAnswer(call -> call.getArgument(0));

        IncidentResponseDTO updateIncidentStatus = incidentService.updateIncidentStatus(incidentId,
                new UpdateStatusDTO(Status.INPROGRESS));

        verify(incidentRepository).findById(anyLong());

        assertNotNull(updateIncidentStatus);
        assertEquals(Status.INPROGRESS, updateIncidentStatus.getStatus());
        assertTrue(updateIncidentStatus.getUpdatedDate().isAfter(oldUpdatedDate));

        verify(auditService).createAudit(
                anyLong(),
                eq(AuditAction.STATUS_CHANGED),
                anyString(),
                eq("Incident status updated from OPEN to INPROGRESS"));

    }

    @Test
    void updateIncidentStatus_inprogressToResolved_updatesStatusAndDate() {

        mockIncident.setStatus(Status.INPROGRESS);
        LocalDateTime oldUpdatedDate = mockIncident.getUpdatedDate();

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(mockIncident));

        when(incidentRepository.save(any(Incident.class))).thenAnswer(call -> call.getArgument(0));

        System.out.println(mockIncident.getStatus());
        IncidentResponseDTO result = incidentService.updateIncidentStatus(incidentId,
                new UpdateStatusDTO(Status.RESOLVED));

        verify(incidentRepository).findById(anyLong());

        assertNotNull(result);
        assertEquals(Status.RESOLVED, result.getStatus());
        assertTrue(result.getUpdatedDate().isAfter(oldUpdatedDate));

        verify(incidentRepository).save(any(Incident.class));
        verify(auditService).createAudit(
                anyLong(),
                eq(AuditAction.STATUS_CHANGED),
                anyString(),
                eq("Incident status updated from INPROGRESS to RESOLVED"));

    }
}
