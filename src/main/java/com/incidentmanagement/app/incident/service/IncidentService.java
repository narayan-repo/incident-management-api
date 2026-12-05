package com.incidentmanagement.app.incident.service;

import java.time.LocalDateTime;
import java.util.Optional;

import com.incidentmanagement.app.incident.dto.*;
import com.incidentmanagement.app.incident.exception.IncidentCommentNotFoundException;
import com.incidentmanagement.app.incident.mapper.IncidentCommentMapper;
import com.incidentmanagement.app.incident.model.IncidentComment;
import com.incidentmanagement.app.incident.repository.IncidentCommentRepository;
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
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final IncidentCommentRepository commentRepository;

    public IncidentResponseDTO createIncident(IncidentRequestDTO incidentRequestDTO) {

        Incident incident = IncidentMapper.mapIncidentRequestDtoToIncident(incidentRequestDTO);

        incident.setStatus(Status.OPEN);
        incident.setCreatedDate(LocalDateTime.now());
        incident.setUpdatedDate(LocalDateTime.now());

        return IncidentMapper.mapIncidentToIncidentResponseDto(incidentRepository.save(incident));
    }

    public IncidentResponseDTO getIncidentById(Long id) {
        return IncidentMapper.mapIncidentToIncidentResponseDto(getIncidentOrElseThrow(id));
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

        return incidentRepository.findBy(
                spec,
                query -> query.as(IncidentSummaryView.class).page(pageable));

    }

    public IncidentResponseDTO updateIncidentStatus(Long id, UpdateStatusDTO status) {

        Incident incident = getIncidentOrElseThrow(id);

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

        return IncidentMapper.mapIncidentToIncidentResponseDto(incidentRepository.save(incident));
    }

    @Transactional
    public void deleteIncidentById(Long id) {
        incidentRepository.delete(getIncidentOrElseThrow(id));
    }

    private Incident getIncidentOrElseThrow(Long id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new IncidentNotFoundException("Incident with id:" + id + " not found"));
    }

    public Page<IncidentCommentResponseDTO> getComments(Long id, Pageable pageable) {
        Incident incident = getIncidentOrElseThrow(id);
        return commentRepository.findAllByIncident(incident, pageable)
                .map(IncidentCommentMapper::toResponseDTO);
    }

    @Transactional
    public IncidentCommentResponseDTO addComment(Long id, IncidentCommentRequestDTO requestDto) {
        Incident incident = getIncidentOrElseThrow(id);

        IncidentComment comment = IncidentCommentMapper.toEntity(requestDto);

        incident.addComment(comment);
        comment.getIncident().setUpdatedDate(LocalDateTime.now());

        commentRepository.flush();

        return IncidentCommentMapper.toResponseDTO(comment);
    }

    @Transactional
    public IncidentCommentResponseDTO updateComment(
            Long incidentId,
            Long commentId,
            IncidentCommentRequestDTO requestDTO) {

        IncidentComment comment = getCommentOrElseThrow(commentId, incidentId);

        comment.setAuthor(requestDTO.getAuthor());
        comment.setComment(requestDTO.getComment());
        comment.setUpdatedDate(LocalDateTime.now());

        comment.getIncident().setUpdatedDate(LocalDateTime.now());

        return IncidentCommentMapper.toResponseDTO(comment);
    }

    @Transactional
    public void deleteComment(Long incidentId, Long commentId) {
        IncidentComment comment = getCommentOrElseThrow(commentId, incidentId);
        comment.getIncident().setUpdatedDate(LocalDateTime.now());
        commentRepository.delete(comment);
    }

    private IncidentComment getCommentOrElseThrow(Long commentId, Long incidentId) {
        Optional<IncidentComment> comment = commentRepository.findByIdAndIncidentId(commentId, incidentId);
        return comment.orElseThrow(
                () -> new IncidentCommentNotFoundException("Comment #" + commentId +
                        " on Incident #" + incidentId + " doesn't exist"));
    }
}
