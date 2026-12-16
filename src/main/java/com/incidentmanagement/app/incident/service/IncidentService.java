package com.incidentmanagement.app.incident.service;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import com.incidentmanagement.app.incident.dto.*;
import com.incidentmanagement.app.incident.event.IncidentCommentAddedEvent;
import com.incidentmanagement.app.incident.event.IncidentCommentDeletedEvent;
import com.incidentmanagement.app.incident.event.IncidentCommentUpdatedEvent;
import com.incidentmanagement.app.incident.event.IncidentCreatedEvent;
import com.incidentmanagement.app.incident.event.IncidentDeletedEvent;
import com.incidentmanagement.app.incident.event.IncidentStatusUpdatedEvent;
import com.incidentmanagement.app.incident.exception.IncidentCommentNotFoundException;
import com.incidentmanagement.app.incident.mapper.IncidentCommentMapper;
import com.incidentmanagement.app.incident.model.IncidentComment;
import com.incidentmanagement.app.incident.repository.IncidentCommentRepository;

import org.slf4j.MDC;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import com.incidentmanagement.app.incident.exception.IncidentNotFoundException;
import com.incidentmanagement.app.incident.exception.InvalidStatusStateException;
import com.incidentmanagement.app.incident.model.Incident;
import com.incidentmanagement.app.incident.model.Severity;
import com.incidentmanagement.app.incident.model.Status;
import com.incidentmanagement.app.incident.model.views.IncidentSummaryView;
import com.incidentmanagement.app.incident.repository.IncidentRepository;
import com.incidentmanagement.app.incident.mapper.IncidentMapper;
import com.incidentmanagement.app.incident.specs.IncidentSpecifications;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
@Slf4j
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final IncidentCommentRepository commentRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public IncidentResponseDTO createIncident(IncidentRequestDTO incidentRequestDTO) {

        log.info("Creating incident with severity={} applicationName={}",
                incidentRequestDTO.getSeverity(),
                incidentRequestDTO.getApplicationName());
        Incident incident = IncidentMapper.mapIncidentRequestDtoToIncident(incidentRequestDTO);

        incident.setStatus(Status.OPEN);
        incident.setCreatedDate(LocalDateTime.now());
        incident.setUpdatedDate(LocalDateTime.now());

        Incident savedIncident = incidentRepository.save(incident);

        eventPublisher.publishEvent(new IncidentCreatedEvent(
                savedIncident.getId(),
                savedIncident.getTitle(),
                savedIncident.getApplicationName(),
                savedIncident.getSeverity(),
                savedIncident.getStatus(),
                getCorrelationId()));

        log.info("Incident created successfully with id={}", savedIncident.getId());

        return IncidentMapper.mapIncidentToIncidentResponseDto(savedIncident);
    }

    public IncidentResponseDTO getIncidentById(Long id) {
        Incident incident = getIncidentOrElseThrow(id);
        log.info("Successfully retrieved incident #{}", id);
        return IncidentMapper.mapIncidentToIncidentResponseDto(incident);
    }

    public Page<IncidentSummaryView> getAllIncidents(Status status, Severity severity, String title,
            String applicationName, Pageable pageable) {

        Specification<Incident> spec = Specification.allOf();

        if (status != null)
            spec = spec.and(IncidentSpecifications.hasStatus(status));

        if (severity != null)
            spec = spec.and(IncidentSpecifications.hasSeverity(severity));

        if (title != null && !title.isBlank())
            spec = spec.and(IncidentSpecifications.titleLike(title));

        if (applicationName != null && !applicationName.isBlank())
            spec = spec.and(IncidentSpecifications.applicationNameLike(applicationName));

        Page<IncidentSummaryView> incidents = incidentRepository.findBy(
                spec,
                query -> query.as(IncidentSummaryView.class).page(pageable));

        log.info("Retrieved {} incidents for page {}",
                incidents.getNumberOfElements(),
                pageable.getPageNumber());

        return incidents;

    }

    @Transactional
    public IncidentResponseDTO updateIncidentStatus(Long id, UpdateStatusDTO status) {

        Incident incident = getIncidentOrElseThrow(id);
        Status previousStatus = incident.getStatus();

        if (status.getStatus() == incident.getStatus())
            throw new InvalidStatusStateException("Incident status is already " + status.getStatus());

        switch (incident.getStatus()) {
            case OPEN:
                if (status.getStatus() == Status.RESOLVED)
                    throw new InvalidStatusStateException("Incident status cannot be changed from OPEN->RESOLVED");
                break;
            case INPROGRESS:
                if (status.getStatus() == Status.OPEN)
                    throw new InvalidStatusStateException("Incident status cannot be changed from INPROGRESS->OPEN");
                break;
            case RESOLVED:
                throw new InvalidStatusStateException("Incident status cannot be changed from RESOLVED->"
                        + status.getStatus());
            default:

        }

        incident.setStatus(status.getStatus());
        incident.setUpdatedDate(LocalDateTime.now());

        Incident saved = incidentRepository.save(incident);

        eventPublisher.publishEvent(new IncidentStatusUpdatedEvent(
                id,
                getCorrelationId(),
                previousStatus,
                saved.getStatus()));

        log.info("Updated incident #{} status from {} to {}", id, previousStatus, saved.getStatus());

        return IncidentMapper.mapIncidentToIncidentResponseDto(saved);
    }

    @Transactional
    public void deleteIncidentById(Long id) {

        Incident incident = getIncidentOrElseThrow(id);
        incidentRepository.delete(incident);

        eventPublisher.publishEvent(new IncidentDeletedEvent(
                incident.getId(),
                incident.getTitle(),
                incident.getApplicationName(),
                incident.getSeverity(),
                incident.getStatus(),
                getCorrelationId()));

        log.info("Deleted incident #{}", id);
    }

    private Incident getIncidentOrElseThrow(Long id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Incident #{} not found", id);
                    return new IncidentNotFoundException("Incident with id:" + id + " not found");
                });
    }

    public Page<IncidentCommentResponseDTO> getComments(Long id, Pageable pageable) {
        Incident incident = getIncidentOrElseThrow(id);
        Page<IncidentCommentResponseDTO> comments = commentRepository.findAllByIncident(incident, pageable)
                .map(IncidentCommentMapper::toResponseDTO);
        log.info("Retrieved {} comments for incident #{}",
                comments.getNumberOfElements(),
                id);
        return comments;
    }

    @Transactional
    public IncidentCommentResponseDTO addComment(Long id, IncidentCommentRequestDTO requestDto) {
        Incident incident = getIncidentOrElseThrow(id);

        IncidentComment comment = IncidentCommentMapper.toEntity(requestDto);

        incident.addComment(comment);
        comment.getIncident().setUpdatedDate(LocalDateTime.now());

        commentRepository.flush();

        eventPublisher.publishEvent(new IncidentCommentAddedEvent(
                id,
                comment.getId(),
                comment.getAuthor(),
                getCorrelationId()));

        log.info("Comment created successfully with id={} for incident #{}",
                comment.getId(),
                id);

        return IncidentCommentMapper.toResponseDTO(comment);
    }

    @Transactional
    public IncidentCommentResponseDTO updateComment(
            Long incidentId,
            Long commentId,
            IncidentCommentRequestDTO requestDTO) {

        IncidentComment comment = getCommentOrElseThrow(commentId, incidentId);

        boolean authorChanged = !Objects.equals(comment.getAuthor(), requestDTO.getAuthor());
        boolean commentChanged = !Objects.equals(comment.getComment(), requestDTO.getComment());

        if (!authorChanged && !commentChanged) {
            return IncidentCommentMapper.toResponseDTO(comment);
        }

        comment.setAuthor(requestDTO.getAuthor());
        comment.setComment(requestDTO.getComment());
        comment.setUpdatedDate(LocalDateTime.now());

        comment.getIncident().setUpdatedDate(LocalDateTime.now());

        eventPublisher.publishEvent(new IncidentCommentUpdatedEvent(
                incidentId,
                comment.getId(),
                commentChanged,
                authorChanged,
                getCorrelationId()));

        log.info("Comment #{} in incident #{} successfully updated", commentId, incidentId);

        return IncidentCommentMapper.toResponseDTO(comment);
    }

    @Transactional
    public void deleteComment(Long incidentId, Long commentId) {
        IncidentComment comment = getCommentOrElseThrow(commentId, incidentId);
        comment.getIncident().setUpdatedDate(LocalDateTime.now());
        commentRepository.delete(comment);

        eventPublisher.publishEvent(new IncidentCommentDeletedEvent(
                incidentId,
                comment.getId(),
                comment.getAuthor(),
                getCorrelationId()));

        log.info("Deleted comment #{} in incident #{}", commentId, incidentId);
    }

    private IncidentComment getCommentOrElseThrow(Long commentId, Long incidentId) {
        Optional<IncidentComment> comment = commentRepository.findByIdAndIncidentId(commentId, incidentId);
        return comment.orElseThrow(
                () -> {
                    log.warn("Comment #{} in incident #{} not found", commentId, incidentId);
                    return new IncidentCommentNotFoundException("Comment #" + commentId +
                            " in Incident #" + incidentId + " doesn't exist");
                });
    }

    private String getCorrelationId() {
        return MDC.get("correlationId") != null ? MDC.get("correlationId").toString() : "";
    }
}
