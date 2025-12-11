package dev.burgerman.bitelo.model.exception;

import dev.burgerman.bitelo.model.enums.DomainErrorType;

public class DomainException extends RuntimeException {
    private final DomainErrorType errorType;

    public DomainException(String message, DomainErrorType errorType) {
        super(message);
        this.errorType = errorType;
    }

    public DomainErrorType getErrorType() {
        return errorType;
    };
}
