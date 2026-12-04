package com.incidentmanagement.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class IncidentCommentRequestDTO {

    @NotBlank
    @Size(min = 10, max = 500)
    private String comment;

    @NotBlank
    @Size(max = 20)
    private String author;

}
