package com.incidentmanagement.app.exception;

public class InvalidStatusStateException extends RuntimeException{

    public InvalidStatusStateException(String message) {
        super(message);
    }
    
}
