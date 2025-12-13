package org.example.exception;

public class UnauthorizedOperationException extends AppException {
    public UnauthorizedOperationException(String message) {
        super(message);
    }
}
