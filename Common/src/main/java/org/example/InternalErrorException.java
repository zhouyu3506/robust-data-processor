package org.example;

public class InternalErrorException extends Exception {

    public InternalErrorException(String message, Throwable cause) {
        super(message, cause);
    }
}
