package com.incidentmanagement.app.exception;

public class IncidentCommentNotFoundException extends RuntimeException {
    public IncidentCommentNotFoundException(String message) {
        super(message);
    }
}
