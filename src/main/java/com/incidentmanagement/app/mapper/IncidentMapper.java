package com.incidentmanagement.app.mapper;

import com.incidentmanagement.app.dto.IncidentRequestDTO;
import com.incidentmanagement.app.dto.IncidentResponseDTO;
import com.incidentmanagement.app.model.Incident;

public final class IncidentMapper {

    private IncidentMapper() {
    }

    public static IncidentResponseDTO mapIncidentToIncidentResponseDto(Incident incident) {
        IncidentResponseDTO responseDTO = IncidentResponseDTO.builder()
                .id(incident.getId())
                .title(incident.getTitle())
                .description(incident.getDescription())
                .severity(incident.getSeverity())
                .status(incident.getStatus())
                .applicationName(incident.getApplicationName())
                .createdDate(incident.getCreatedDate())
                .updatedDate(incident.getUpdatedDate())
                .comments(incident.getComments().stream()
                        .map(IncidentCommentMapper::toResponseDTO)
                        .toList())
                .build();

        return responseDTO;
    }

    public static Incident mapIncidentRequestDtoToIncident(IncidentRequestDTO incidentRequestDTO) {
        Incident incident = Incident.builder()
                .title(incidentRequestDTO.getTitle())
                .description(incidentRequestDTO.getDescription())
                .severity(incidentRequestDTO.getSeverity())
                .applicationName(incidentRequestDTO.getApplicationName())
                .build();

        return incident;
    }
}
