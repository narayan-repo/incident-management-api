package com.incidentmanagement.app.dto;

import com.incidentmanagement.app.model.Status;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class UpdateStatusDTO {

    @NotNull
    private Status status;
}
