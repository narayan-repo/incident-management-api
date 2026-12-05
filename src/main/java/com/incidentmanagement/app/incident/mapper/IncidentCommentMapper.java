package com.incidentmanagement.app.incident.mapper;

import java.time.LocalDateTime;

import com.incidentmanagement.app.incident.dto.IncidentCommentRequestDTO;
import com.incidentmanagement.app.incident.dto.IncidentCommentResponseDTO;
import com.incidentmanagement.app.incident.model.IncidentComment;

public interface IncidentCommentMapper {

    public static IncidentCommentResponseDTO toResponseDTO(IncidentComment comment) {
        return IncidentCommentResponseDTO.builder()
                .id(comment.getId())
                .author(comment.getAuthor())
                .comment(comment.getComment())
                .createdDate(comment.getCreatedDate())
                .updatedDate(comment.getUpdatedDate())
                .incidentId(comment.getIncident().getId())
                .build();
    }

    public static IncidentComment toEntity(IncidentCommentRequestDTO comment) {
        return IncidentComment.builder()
                .author(comment.getAuthor())
                .comment(comment.getComment())
                .createdDate(LocalDateTime.now())
                .updatedDate(LocalDateTime.now())
                .build();
    }
}
