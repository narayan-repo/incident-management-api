package com.incidentmanagement.app.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.incidentmanagement.app.model.Severity;
import com.incidentmanagement.app.model.Status;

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
