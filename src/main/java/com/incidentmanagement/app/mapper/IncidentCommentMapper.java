package com.incidentmanagement.app.mapper;

import java.time.LocalDateTime;

import com.incidentmanagement.app.dto.IncidentCommentRequestDTO;
import com.incidentmanagement.app.dto.IncidentCommentResponseDTO;
import com.incidentmanagement.app.model.IncidentComment;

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
