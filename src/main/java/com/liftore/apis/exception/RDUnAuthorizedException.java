package com.liftore.apis.exception;

public class RDUnAuthorizedException extends RuntimeException {
    public RDUnAuthorizedException() {
    }
    public RDUnAuthorizedException(String message) {
        super(message);
    }
}