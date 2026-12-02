package com.incidentmanagement.app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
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
    public ResponseEntity<List<IncidentResponseDTO>> getAllIncidents() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(incidentService.getAllIncidents());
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

    @GetMapping("/status/{status}")
    public ResponseEntity<List<IncidentResponseDTO>> getIncidentsByStatus(@PathVariable Status status) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(incidentService.getIncidentsByStatus(status));
    }

    @GetMapping("/severity/{severity}")
    public ResponseEntity<List<IncidentResponseDTO>> getIncidentsByStatus(@PathVariable Severity severity) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(incidentService.getIncidentsBySeverity(severity));
    }

    @GetMapping("/application/{application}")
    public ResponseEntity<List<IncidentResponseDTO>> getIncidentsByApplicationName(@PathVariable String application) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(incidentService.getIncidentsByApplicationName(application));
    }

}
