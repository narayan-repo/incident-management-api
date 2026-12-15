package com.incidentmanagement.app.incident.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.incidentmanagement.app.incident.dto.IncidentCommentRequestDTO;
import com.incidentmanagement.app.incident.dto.IncidentCommentResponseDTO;
import com.incidentmanagement.app.incident.dto.IncidentRequestDTO;
import com.incidentmanagement.app.incident.dto.IncidentResponseDTO;
import com.incidentmanagement.app.incident.dto.UpdateStatusDTO;
import com.incidentmanagement.app.incident.model.Status;
import com.incidentmanagement.app.incident.model.views.IncidentSummaryView;
import com.incidentmanagement.app.incident.model.Severity;
import com.incidentmanagement.app.incident.service.IncidentService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/incidents")
@AllArgsConstructor
@Slf4j
public class IncidentController {

    private final IncidentService incidentService;

    @PostMapping
    public ResponseEntity<IncidentResponseDTO> createIncident(
            @Valid @RequestBody IncidentRequestDTO incident) {
        log.info("Request received to create incident");
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(incidentService.createIncident(incident));

    }

    @GetMapping("/{id}")
    public ResponseEntity<IncidentResponseDTO> getIncidentById(@PathVariable Long id) {
        log.info("Request received to fetch incident #{}", id);
        IncidentResponseDTO responseDTO = incidentService.getIncidentById(id);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(responseDTO);
    }

    @GetMapping
    public ResponseEntity<Page<IncidentSummaryView>> getAllIncidents(
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Severity severity,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String applicationName,
            Pageable pageable) {
        log.info("Request received to fetch incidents with status={} severity={} page={} size={}",
                status,
                severity,
                pageable.getPageNumber(),
                pageable.getPageSize());
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(incidentService.getAllIncidents(status, severity, title, applicationName, pageable));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<IncidentResponseDTO> updateIncidentStatus(@Valid @RequestBody UpdateStatusDTO status,
            @PathVariable Long id) {
        log.info("Request received to update status to {} for incident #{}", status.getStatus(), id);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(incidentService.updateIncidentStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIncidentById(@PathVariable Long id) {
        log.info("Request received to delete incident #{}", id);
        incidentService.deleteIncidentById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/comments")
    public ResponseEntity<Page<IncidentCommentResponseDTO>> getComments(
            @PathVariable Long id,
            Pageable pageable) {
        log.info("Request received to get all comments for incident #{}", id);
        return ResponseEntity.status(HttpStatus.OK).body(
                incidentService.getComments(id, pageable));

    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<IncidentCommentResponseDTO> addComment(
            @PathVariable Long id,
            @Valid @RequestBody IncidentCommentRequestDTO requestDto) {
        log.info("Request received to create comment in incident #{}", id);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                incidentService.addComment(id, requestDto));
    }

    @PutMapping("/{id}/comments/{commentId}")
    public ResponseEntity<IncidentCommentResponseDTO> updateComment(
            @PathVariable Long id,
            @PathVariable Long commentId,
            @Valid @RequestBody IncidentCommentRequestDTO requestDTO) {
        log.info("Request received to update comment #{} in incident #{}", commentId, id);
        return ResponseEntity.status(HttpStatus.OK).body(
                incidentService.updateComment(id, commentId, requestDTO));

    }

    @DeleteMapping("/{id}/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable Long id,
            @PathVariable Long commentId) {
        log.info("Request received to delete comment #{} from incident #{}", commentId, id);
        incidentService.deleteComment(id, commentId);
        return ResponseEntity.noContent().build();
    }

}
