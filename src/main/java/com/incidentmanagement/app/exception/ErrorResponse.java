package com.incidentmanagement.app.exception;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class ErrorResponse {
    int status;
    String message;
    String description;
    LocalDateTime timestamp;
}
