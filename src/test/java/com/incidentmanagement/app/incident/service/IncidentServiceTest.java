package com.incidentmanagement.app.incident.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.incidentmanagement.app.incident.dto.IncidentCommentRequestDTO;
import com.incidentmanagement.app.incident.dto.IncidentCommentResponseDTO;
import com.incidentmanagement.app.incident.dto.IncidentRequestDTO;
import com.incidentmanagement.app.incident.dto.IncidentResponseDTO;
import com.incidentmanagement.app.incident.dto.UpdateStatusDTO;
import com.incidentmanagement.app.incident.event.IncidentCommentAddedEvent;
import com.incidentmanagement.app.incident.event.IncidentCommentDeletedEvent;
import com.incidentmanagement.app.incident.event.IncidentCommentUpdatedEvent;
import com.incidentmanagement.app.incident.event.IncidentCreatedEvent;
import com.incidentmanagement.app.incident.event.IncidentDeletedEvent;
import com.incidentmanagement.app.incident.event.IncidentStatusUpdatedEvent;
import com.incidentmanagement.app.incident.exception.IncidentCommentNotFoundException;
import com.incidentmanagement.app.incident.exception.IncidentNotFoundException;
import com.incidentmanagement.app.incident.exception.InvalidStatusStateException;
import com.incidentmanagement.app.incident.model.Incident;
import com.incidentmanagement.app.incident.model.IncidentComment;
import com.incidentmanagement.app.incident.model.Severity;
import com.incidentmanagement.app.incident.model.Status;
import com.incidentmanagement.app.incident.repository.IncidentCommentRepository;
import com.incidentmanagement.app.incident.repository.IncidentRepository;

@ExtendWith(MockitoExtension.class)
public class IncidentServiceTest {

    @Mock
    private IncidentRepository incidentRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Mock
    private IncidentCommentRepository commentRepository;

    @InjectMocks
    private IncidentService incidentService;

    private Incident mockIncident;

    private IncidentComment mockComment;

    private final Long incidentId = 1L;
    private final Long commentId = 1L;

    @BeforeEach
    void setUp() {

        mockIncident = new Incident();
        mockIncident.setId(incidentId);
        mockIncident.setApplicationName("FORGEROCK");
        mockIncident.setDescription("Users hitting 504 Gateway Timeout errors when logging in via ForgeRock SSO.");
        mockIncident.setTitle("SSO login timeout on production portal");

        mockComment = new IncidentComment();
        mockComment.setId(commentId);
        mockComment.setAuthor("alice");
        mockComment.setComment("Investigating load balancer logs and upstream ForgeRock node latency.");
        mockComment.setCreatedDate(LocalDateTime.of(2000, 1, 1, 0, 0));
        mockComment.setUpdatedDate(LocalDateTime.of(2000, 1, 1, 0, 0));

        mockIncident.addComment(mockComment);

        mockIncident.setStatus(Status.OPEN);
        mockIncident.setSeverity(Severity.HIGH);
        mockIncident.setCreatedDate(LocalDateTime.of(2000, 1, 1, 0, 0));
        mockIncident.setUpdatedDate(LocalDateTime.of(2000, 1, 1, 0, 0));

    }

    @Test
    void createIncident_setsInitialStatusDatesAndPublishesEvent() {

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

        assertEquals(incidentId, incident.getId());
        assertEquals(requestDTO.getTitle(), incident.getTitle());
        assertEquals(requestDTO.getDescription(), incident.getDescription());
        assertEquals(requestDTO.getSeverity(), incident.getSeverity());
        assertEquals(Status.OPEN, incident.getStatus());
        assertEquals(requestDTO.getApplicationName(), incident.getApplicationName());
        assertNotNull(incident.getCreatedDate());
        assertNotNull(incident.getUpdatedDate());

        verify(eventPublisher).publishEvent(new IncidentCreatedEvent(
                incidentId,
                incident.getTitle(),
                incident.getApplicationName(),
                incident.getSeverity(),
                incident.getStatus(),
                ""));
    }

    @Test
    void getIncidentById_whenFound_returnsMappedResponse() {

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(mockIncident));

        IncidentResponseDTO result = incidentService.getIncidentById(incidentId);

        verify(incidentRepository).findById(incidentId);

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

        verify(incidentRepository).findById(incidentId);
    }

    @Test
    void deleteIncidentById_whenIncidentExists_deletesAndPublishesEvent() {

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(mockIncident));
        incidentService.deleteIncidentById(incidentId);

        verify(incidentRepository).findById(incidentId);
        verify(incidentRepository).delete(mockIncident);

        verify(eventPublisher).publishEvent(new IncidentDeletedEvent(
                mockIncident.getId(),
                mockIncident.getTitle(),
                mockIncident.getApplicationName(),
                mockIncident.getSeverity(),
                mockIncident.getStatus(),
                ""));
    }

    @Test
    void deleteIncidentById_whenIncidentNotExists_throwsNotFound() {

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.empty());

        assertThrows(IncidentNotFoundException.class, () -> incidentService.deleteIncidentById(incidentId));

        verify(incidentRepository).findById(incidentId);
        verifyNoInteractions(eventPublisher);
        verify(incidentRepository, never()).delete(any(Incident.class));
    }

    @Test
    void updateIncidentStatus_openToResolved_throwsException() {

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(mockIncident));

        InvalidStatusStateException exception = assertThrows(
                InvalidStatusStateException.class,
                () -> incidentService.updateIncidentStatus(incidentId, new UpdateStatusDTO(Status.RESOLVED)));

        verify(incidentRepository).findById(incidentId);
        assertEquals("Incident status cannot be changed from OPEN->RESOLVED", exception.getMessage());
        verify(incidentRepository, never()).save(any());
        verifyNoInteractions(eventPublisher);

    }

    @Test
    void updateIncidentStatus_inprogressToOpen_throwsException() {

        mockIncident.setStatus(Status.INPROGRESS);

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(mockIncident));

        InvalidStatusStateException exception = assertThrows(InvalidStatusStateException.class, () -> {
            incidentService.updateIncidentStatus(incidentId, new UpdateStatusDTO(Status.OPEN));
        });

        verify(incidentRepository).findById(incidentId);
        assertEquals("Incident status cannot be changed from INPROGRESS->OPEN", exception.getMessage());
        verify(incidentRepository, never()).save(any());
        verifyNoInteractions(eventPublisher);

    }

    @Test
    void updateIncidentStatus_resolvedToOpen_throwsException() {

        mockIncident.setStatus(Status.RESOLVED);

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(mockIncident));

        InvalidStatusStateException exception = assertThrows(InvalidStatusStateException.class, () -> {
            incidentService.updateIncidentStatus(incidentId, new UpdateStatusDTO(Status.OPEN));
        });

        verify(incidentRepository).findById(incidentId);
        assertEquals("Incident status cannot be changed from RESOLVED->OPEN", exception.getMessage());
        verify(incidentRepository, never()).save(any());
        verifyNoInteractions(eventPublisher);

    }

    @Test
    void updateIncidentStatus_resolvedToInprogress_throwsException() {

        mockIncident.setStatus(Status.RESOLVED);

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(mockIncident));

        InvalidStatusStateException exception = assertThrows(InvalidStatusStateException.class, () -> {
            incidentService.updateIncidentStatus(incidentId, new UpdateStatusDTO(Status.INPROGRESS));
        });

        verify(incidentRepository).findById(incidentId);
        assertEquals("Incident status cannot be changed from RESOLVED->INPROGRESS", exception.getMessage());
        verify(incidentRepository, never()).save(any());
        verifyNoInteractions(eventPublisher);

    }

    @Test
    void updateIncidentStatus_toSameStatus_throwsException() {
        Long incidentId = 1L;

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(mockIncident));

        InvalidStatusStateException exception = assertThrows(InvalidStatusStateException.class, () -> {
            incidentService.updateIncidentStatus(incidentId, new UpdateStatusDTO(Status.OPEN));
        });

        verify(incidentRepository).findById(incidentId);
        assertEquals("Incident status is already " + Status.OPEN, exception.getMessage());
        verify(incidentRepository, never()).save(any());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void updateIncidentStatus_openToInProgress_updatesStatusAndDate() {

        LocalDateTime oldUpdatedDate = mockIncident.getUpdatedDate();

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(mockIncident));
        when(incidentRepository.save(any(Incident.class))).thenAnswer(call -> call.getArgument(0));

        IncidentResponseDTO updateIncidentStatus = incidentService.updateIncidentStatus(incidentId,
                new UpdateStatusDTO(Status.INPROGRESS));

        verify(incidentRepository).findById(incidentId);

        verify(incidentRepository).save(any(Incident.class));

        assertNotNull(updateIncidentStatus);
        assertEquals(Status.INPROGRESS, updateIncidentStatus.getStatus());
        assertTrue(updateIncidentStatus.getUpdatedDate().isAfter(oldUpdatedDate));

        verify(eventPublisher).publishEvent(new IncidentStatusUpdatedEvent(
                incidentId,
                "",
                Status.OPEN,
                Status.INPROGRESS));
    }

    @Test
    void updateIncidentStatus_inprogressToResolved_updatesStatusAndDate() {

        mockIncident.setStatus(Status.INPROGRESS);
        LocalDateTime oldUpdatedDate = mockIncident.getUpdatedDate();

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(mockIncident));

        when(incidentRepository.save(any(Incident.class))).thenAnswer(call -> call.getArgument(0));

        IncidentResponseDTO result = incidentService.updateIncidentStatus(incidentId,
                new UpdateStatusDTO(Status.RESOLVED));

        verify(incidentRepository).findById(incidentId);

        assertNotNull(result);
        assertEquals(Status.RESOLVED, result.getStatus());
        assertTrue(result.getUpdatedDate().isAfter(oldUpdatedDate));

        verify(incidentRepository).save(any(Incident.class));
        verify(eventPublisher).publishEvent(new IncidentStatusUpdatedEvent(
                incidentId,
                "",
                Status.INPROGRESS,
                Status.RESOLVED));

    }

    @Test
    void updateIncidentStatus_missingIncident_throwsException() {
        when(incidentRepository.findById(incidentId)).thenReturn(Optional.empty());

        IncidentNotFoundException ex = assertThrows(IncidentNotFoundException.class,
                () -> incidentService.updateIncidentStatus(incidentId, new UpdateStatusDTO(Status.INPROGRESS)));

        verify(incidentRepository).findById(incidentId);
        assertEquals("Incident with id:" + incidentId + " not found", ex.getMessage());

        verify(incidentRepository, never()).save(any(Incident.class));
        verifyNoInteractions(eventPublisher);

    }

    @Test
    void addComment_whenIncidentFound_createsCommentUpdatesDate() {

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(mockIncident));

        LocalDateTime previous = mockIncident.getUpdatedDate();

        IncidentCommentRequestDTO commentDto = new IncidentCommentRequestDTO();
        commentDto.setAuthor("test author");
        commentDto.setComment("test comment");

        IncidentCommentResponseDTO comment = incidentService.addComment(incidentId, commentDto);

        verify(incidentRepository).findById(incidentId);

        verify(commentRepository).flush();

        assertEquals(2, mockIncident.getComments().size());
        assertEquals(incidentId, comment.getIncidentId());
        assertEquals("test author", comment.getAuthor());
        assertEquals("test comment", comment.getComment());
        assertNotNull(comment.getCreatedDate());
        assertNotNull(comment.getUpdatedDate());

        assertTrue(mockIncident.getUpdatedDate().isAfter(previous));

        verify(eventPublisher).publishEvent(new IncidentCommentAddedEvent(
                incidentId,
                comment.getId(),
                comment.getAuthor(),
                ""));

    }

    @Test
    void addComment_whenIncidentMissing_throwsException() {
        when(incidentRepository.findById(incidentId)).thenReturn(Optional.empty());

        IncidentCommentRequestDTO commentDto = new IncidentCommentRequestDTO();
        commentDto.setAuthor("test author");
        commentDto.setComment("test comment");

        assertThrows(IncidentNotFoundException.class,
                () -> incidentService.addComment(incidentId, commentDto));
        verify(commentRepository, never()).flush();
        verifyNoInteractions(eventPublisher);

    }

    @Test
    void getComments_whenIncidentFound_returnsPage() {

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(mockIncident));
        List<IncidentComment> comments = List.of(mockComment);

        Pageable pageable = PageRequest.of(0, 10);

        Page<IncidentComment> page = new PageImpl<>(comments, pageable, comments.size());

        when(commentRepository.findAllByIncident(mockIncident, pageable)).thenReturn(page);

        Page<IncidentCommentResponseDTO> commentsPage = incidentService.getComments(incidentId, pageable);

        verify(incidentRepository).findById(incidentId);

        assertNotNull(commentsPage);
        assertFalse(commentsPage.getContent().isEmpty());
        assertEquals(1, commentsPage.getNumberOfElements());
        assertEquals(0, commentsPage.getNumber());
        assertEquals(10, commentsPage.getSize());

        IncidentCommentResponseDTO commentResponseDto = commentsPage.getContent().get(0);

        assertEquals(commentId, commentResponseDto.getId());
        assertEquals(mockComment.getAuthor(), commentResponseDto.getAuthor());
        assertEquals(mockComment.getComment(), commentResponseDto.getComment());
        assertEquals(mockComment.getCreatedDate(), commentResponseDto.getCreatedDate());
        assertEquals(mockComment.getUpdatedDate(), commentResponseDto.getUpdatedDate());
        assertEquals(incidentId, commentResponseDto.getIncidentId());

        verify(commentRepository).findAllByIncident(mockIncident, pageable);

    }

    @Test
    void getComments_whenIncidentMissing_throwsException() {

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.empty());

        Pageable pageable = PageRequest.of(0, 10);

        IncidentNotFoundException ex = assertThrows(IncidentNotFoundException.class,
                () -> incidentService.getComments(incidentId, pageable));

        assertEquals("Incident with id:" + incidentId + " not found", ex.getMessage());

        verify(incidentRepository).findById(incidentId);
        verifyNoInteractions(commentRepository);

    }

    @Test
    void updateComment_whenFound_authorAndCommentChanged_updatesBothAndDate() {

        when(commentRepository.findByIdAndIncidentId(commentId, incidentId))
                .thenReturn(Optional.of(mockComment));

        LocalDateTime previousCommentDate = mockComment.getUpdatedDate();
        LocalDateTime previousIncidentDate = mockIncident.getUpdatedDate();

        IncidentCommentRequestDTO commentDto = new IncidentCommentRequestDTO();
        commentDto.setAuthor("test author");
        commentDto.setComment("test comment");

        IncidentCommentResponseDTO updateComment = incidentService.updateComment(incidentId, commentId, commentDto);

        assertEquals("test author", updateComment.getAuthor());
        assertEquals("test comment", updateComment.getComment());
        assertTrue(updateComment.getUpdatedDate().isAfter(previousCommentDate));
        assertTrue(mockIncident.getUpdatedDate().isAfter(previousIncidentDate));

        verify(commentRepository).findByIdAndIncidentId(commentId, incidentId);
        verify(eventPublisher).publishEvent(new IncidentCommentUpdatedEvent(
                incidentId,
                commentId,
                true,
                true,
                ""));

    }

    @Test
    void updateComment_whenFound_authorChanged_updatesAuthorAndDate() {

        when(commentRepository.findByIdAndIncidentId(commentId, incidentId))
                .thenReturn(Optional.of(mockComment));

        LocalDateTime previousCommentDate = mockComment.getUpdatedDate();
        LocalDateTime previousIncidentDate = mockIncident.getUpdatedDate();

        IncidentCommentRequestDTO commentDto = new IncidentCommentRequestDTO();
        commentDto.setAuthor("test author");
        commentDto.setComment(mockComment.getComment());

        IncidentCommentResponseDTO updateComment = incidentService.updateComment(incidentId, commentId, commentDto);

        assertEquals("test author", updateComment.getAuthor());
        assertEquals(commentDto.getComment(), updateComment.getComment());
        assertTrue(updateComment.getUpdatedDate().isAfter(previousCommentDate));
        assertTrue(mockIncident.getUpdatedDate().isAfter(previousIncidentDate));

        verify(commentRepository).findByIdAndIncidentId(commentId, incidentId);
        verify(eventPublisher).publishEvent(new IncidentCommentUpdatedEvent(
                incidentId,
                commentId,
                false,
                true,
                ""));

    }

    @Test
    void updateComment_whenFound_contentChanged_updatesContentAndDate() {

        when(commentRepository.findByIdAndIncidentId(commentId, incidentId))
                .thenReturn(Optional.of(mockComment));

        LocalDateTime previousCommentDate = mockComment.getUpdatedDate();
        LocalDateTime previousIncidentDate = mockIncident.getUpdatedDate();

        IncidentCommentRequestDTO commentDto = new IncidentCommentRequestDTO();
        commentDto.setComment("test comment");
        commentDto.setAuthor(mockComment.getAuthor());

        IncidentCommentResponseDTO updateComment = incidentService.updateComment(incidentId, commentId, commentDto);

        assertEquals(commentDto.getAuthor(), updateComment.getAuthor());
        assertEquals("test comment", updateComment.getComment());
        assertTrue(updateComment.getUpdatedDate().isAfter(previousCommentDate));
        assertTrue(mockIncident.getUpdatedDate().isAfter(previousIncidentDate));

        verify(commentRepository).findByIdAndIncidentId(commentId, incidentId);
        verify(eventPublisher).publishEvent(new IncidentCommentUpdatedEvent(
                incidentId,
                commentId,
                true,
                false,
                ""));

    }

    @Test
    void updateComment_whenFound_noChanges_returnsSameComment() {

        when(commentRepository.findByIdAndIncidentId(commentId, incidentId))
                .thenReturn(Optional.of(mockComment));

        LocalDateTime previousCommentDate = mockComment.getUpdatedDate();
        LocalDateTime previousIncidentDate = mockIncident.getUpdatedDate();

        IncidentCommentRequestDTO commentDto = new IncidentCommentRequestDTO();
        commentDto.setAuthor(mockComment.getAuthor());
        commentDto.setComment(mockComment.getComment());

        IncidentCommentResponseDTO updateComment = incidentService.updateComment(incidentId, commentId, commentDto);

        assertEquals(commentDto.getAuthor(), updateComment.getAuthor());
        assertEquals(commentDto.getComment(), updateComment.getComment());

        assertEquals(updateComment.getUpdatedDate(), previousCommentDate);
        assertEquals(mockIncident.getUpdatedDate(), previousIncidentDate);

        verify(commentRepository).findByIdAndIncidentId(commentId, incidentId);
        verifyNoInteractions(eventPublisher);

    }

    @Test
    void updateComment_whenMissing_throwsException() {

        when(commentRepository.findByIdAndIncidentId(commentId, incidentId))
                .thenReturn(Optional.empty());

        IncidentCommentRequestDTO commentDto = new IncidentCommentRequestDTO();
        commentDto.setAuthor("test author");
        commentDto.setComment("test comment");

        IncidentCommentNotFoundException ex = assertThrows(
                IncidentCommentNotFoundException.class,
                () -> incidentService.updateComment(incidentId, commentId, commentDto));

        assertEquals("Comment #" + commentId + " in Incident #" + incidentId + " doesn't exist", ex.getMessage());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void deleteComment_whenMissing_throwsException() {

        when(commentRepository.findByIdAndIncidentId(commentId, incidentId))
                .thenReturn(Optional.empty());

        IncidentCommentNotFoundException ex = assertThrows(
                IncidentCommentNotFoundException.class,
                () -> incidentService.deleteComment(incidentId, commentId));

        assertEquals("Comment #" + commentId + " in Incident #" + incidentId + " doesn't exist", ex.getMessage());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void deleteComment_whenFound_deletesCommentUpdatesIncidentDate() {

        when(commentRepository.findByIdAndIncidentId(commentId, incidentId))
                .thenReturn(Optional.of(mockComment));

        LocalDateTime previous = mockIncident.getUpdatedDate();

        incidentService.deleteComment(incidentId, commentId);

        assertTrue(mockIncident.getUpdatedDate().isAfter(previous));

        verify(commentRepository).findByIdAndIncidentId(commentId, incidentId);
        verify(commentRepository).delete(mockComment);
        verify(eventPublisher).publishEvent(new IncidentCommentDeletedEvent(
                incidentId,
                commentId,
                mockComment.getAuthor(),
                ""));

    }

}
