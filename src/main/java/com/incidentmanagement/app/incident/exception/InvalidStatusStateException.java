package com.incidentmanagement.app.incident.exception;

public class InvalidStatusStateException extends RuntimeException{

    public InvalidStatusStateException(String message) {
        super(message);
    }
    
}
