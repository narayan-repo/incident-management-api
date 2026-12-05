package com.incidentmanagement.app.incident.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.incidentmanagement.app.incident.model.Severity;
import com.incidentmanagement.app.incident.model.Status;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class IncidentResponseDTO {

    private Long id;

    private String title;

    private String description;

    private Severity severity;

    private Status status;

    private String applicationName;

    private LocalDateTime createdDate;

    private LocalDateTime updatedDate;

    private List<IncidentCommentResponseDTO> comments;

}
