package com.incidentmanagement.app.incident.dto;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class IncidentCommentResponseDTO {
    private Long id;
    private String comment;
    private String author;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
    private Long incidentId;
}
