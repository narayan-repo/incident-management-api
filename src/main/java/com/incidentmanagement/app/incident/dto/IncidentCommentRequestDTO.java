package com.incidentmanagement.app.incident.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class IncidentCommentRequestDTO {

    @NotBlank(message = "Comment is a required field")
    @Size(min = 10, max = 500, message = "Comment should be between 10 and 500 characters")
    private String comment;

    @NotBlank(message = "Author is a required field")
    @Size(max = 20, message = "Author name should be under 20 characters")
    private String author;

}
