package com.incidentmanagement.app.controller;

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

import com.incidentmanagement.app.dto.IncidentRequestDTO;
import com.incidentmanagement.app.dto.IncidentResponseDTO;
import com.incidentmanagement.app.dto.UpdateStatusDTO;
import com.incidentmanagement.app.model.Status;
import com.incidentmanagement.app.model.Severity;
import com.incidentmanagement.app.service.IncidentService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/incidents")
@AllArgsConstructor
public class IncidentController {

    private final IncidentService incidentService;

    @PostMapping
    public ResponseEntity<IncidentResponseDTO> createIncident(
            @Valid @RequestBody IncidentRequestDTO incident) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(incidentService.createIncident(incident));

    }

    @GetMapping("/{id}")
    public ResponseEntity<IncidentResponseDTO> getIncidentById(@PathVariable Long id) {
        IncidentResponseDTO responseDTO = incidentService.getIncidentById(id);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(responseDTO);
    }

    @GetMapping
    public ResponseEntity<Page<IncidentResponseDTO>> getAllIncidents(
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Severity severity,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String application,
            Pageable pageable) {

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(incidentService.getAllIncidents(status, severity, title, application, pageable));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<IncidentResponseDTO> updateIncidentStatus(@Valid @RequestBody UpdateStatusDTO status,
            @PathVariable Long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(incidentService.updateIncidentStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIncidentById(@PathVariable Long id) {
        incidentService.deleteIncidentById(id);
        return ResponseEntity.noContent().build();
    }

}
