package com.incidentmanagement.app.incident.exception;

import java.time.LocalDateTime;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Builder;
import lombok.Getter;


@Builder 
@Getter
@JsonInclude (JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    int status;
    String message;
    String description;
    Map<String,String> errors;
    LocalDateTime timestamp;
}
