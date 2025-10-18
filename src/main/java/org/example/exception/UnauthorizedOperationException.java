package org.example.exception;

public class UnauthorizedOperationException extends RuntimeException {
    public UnauthorizedOperationException() {
        super();
    }

    public UnauthorizedOperationException(String message) {
        super(message);
    }
}
