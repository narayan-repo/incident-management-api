package com.incidentmanagement.app.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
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
import com.incidentmanagement.app.specs.IncidentSpecifications;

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

    public List<IncidentResponseDTO> getAllIncidents(Status status, Severity severity, String title,
            String applicationName, String sort) {

        Specification<Incident> spec = Specification.allOf();

        if (status != null)
            spec = spec.and(IncidentSpecifications.hasStatus(status));

        if (severity != null)
            spec = spec.and(IncidentSpecifications.hasSeverity(severity));

        if (title != null && !title.isBlank())
            spec = spec.and(IncidentSpecifications.titleLike(title));

        if (applicationName != null && !applicationName.isBlank())
            spec = spec.and(IncidentSpecifications.applicationNameLike(applicationName));

        Sort sorted = Sort.unsorted();

        if (sort != null)
            sorted = Sort.by(sort);

        return incidentRepository.findAll(spec, sorted).stream()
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

    private Incident getIncidentOrElseThrow(Long id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new IncidentNotFoundException("Incident with id:" + id + " not found"));
    }

}
