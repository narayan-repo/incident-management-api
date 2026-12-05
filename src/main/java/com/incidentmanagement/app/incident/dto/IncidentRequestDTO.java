package com.incidentmanagement.app.incident.dto;

import com.incidentmanagement.app.incident.model.Severity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@AllArgsConstructor
@Builder
@Getter
public class IncidentRequestDTO {

    @NotBlank(message = "Title is a required field")
    @Size(min = 10, max = 100, message = "Title should be between 10 and 100 characters")
    private String title;

    @NotBlank(message = "Description is a required field")
    @Size(min = 10, max = 1000, message = "Description should be between 10 and 1000 characters")
    private String description;

    @NotNull(message = "Severity is a required field")
    private Severity severity;

    @NotBlank(message = "Application name is a required field")
    @Size(max = 50, message = "Application name should be under 50 characters")
    private String applicationName;

}
