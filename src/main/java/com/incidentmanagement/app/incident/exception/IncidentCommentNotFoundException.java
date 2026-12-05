package com.incidentmanagement.app.incident.exception;

public class IncidentCommentNotFoundException extends RuntimeException {
    public IncidentCommentNotFoundException(String message) {
        super(message);
    }
}
