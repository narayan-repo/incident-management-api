package com.incidentmanagement.app.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.incidentmanagement.app.dto.IncidentRequestDTO;
import com.incidentmanagement.app.dto.IncidentResponseDTO;
import com.incidentmanagement.app.dto.UpdateStatusDTO;
import com.incidentmanagement.app.exception.IncidentNotFoundException;
import com.incidentmanagement.app.model.Incident;
import com.incidentmanagement.app.model.Severity;
import com.incidentmanagement.app.model.Status;
import com.incidentmanagement.app.repository.IncidentRepository;
import com.incidentmanagement.app.mapper.IncidentMapper;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class IncidentService {

    private final IncidentRepository incidentRepository;

    public IncidentResponseDTO createIncident(IncidentRequestDTO incidentRequestDTO) {

        Incident incident = IncidentMapper.mapIncidentRequestDtoToIncident(incidentRequestDTO);

        incident.setStatus(Status.OPEN);
        incident.setCreatedDate(LocalDateTime.now());
        incident.setUpdatedDate(LocalDateTime.now());

        Incident createdIncident = incidentRepository.save(incident);

        return IncidentMapper.mapIncidentToIncidentResponseDto(createdIncident);
    }

    public IncidentResponseDTO getIncidentById(Long id) {
        return IncidentMapper.mapIncidentToIncidentResponseDto(getIncidentOrElseThrow(id));
    }

    public List<IncidentResponseDTO> getAllIncidents() {

        return incidentRepository.findAll().stream()
                .map(IncidentMapper::mapIncidentToIncidentResponseDto)
                .collect(Collectors.toUnmodifiableList());

    }

    public IncidentResponseDTO updateIncidentStatus(Long id, UpdateStatusDTO status) {

        Incident incident = getIncidentOrElseThrow(id);

        incident.setStatus(status.getStatus());
        incident.setUpdatedDate(LocalDateTime.now());

        return IncidentMapper.mapIncidentToIncidentResponseDto(incidentRepository.save(incident));
    }

    public void deleteIncidentById(Long id) {
        incidentRepository.delete(getIncidentOrElseThrow(id));
    }

    public List<IncidentResponseDTO> getIncidentsByStatus(Status status) {
        return incidentRepository.findByStatus(status).stream()
                .map(IncidentMapper::mapIncidentToIncidentResponseDto)
                .collect(Collectors.toUnmodifiableList());
    }

    private Incident getIncidentOrElseThrow(Long id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new IncidentNotFoundException("Incident with id:" + id + " not found"));
    }

    public List<IncidentResponseDTO> getIncidentsBySeverity(Severity severity) {
        return incidentRepository.findBySeverity(severity).stream()
                .map(IncidentMapper::mapIncidentToIncidentResponseDto)
                .collect(Collectors.toUnmodifiableList());
    }

    public List<IncidentResponseDTO> getIncidentsByApplicationName(String application) {
        return incidentRepository.findByApplicationNameContainingIgnoreCase(application).stream()
                .map(IncidentMapper::mapIncidentToIncidentResponseDto)
                .collect(Collectors.toUnmodifiableList());
    }

}
