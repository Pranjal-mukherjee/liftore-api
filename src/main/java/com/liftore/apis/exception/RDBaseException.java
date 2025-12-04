package com.liftore.apis.exception;

public class RDBaseException extends RuntimeException {

    private int statusCode;

    public RDBaseException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
