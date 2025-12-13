package dev.burgerman.bitelo.model.exception;

import dev.burgerman.bitelo.model.enums.DomainErrorType;

public class InvalidTokenException extends DomainException {
    public InvalidTokenException(String message, DomainErrorType errorType) {
        super(message, errorType);
    }
}
