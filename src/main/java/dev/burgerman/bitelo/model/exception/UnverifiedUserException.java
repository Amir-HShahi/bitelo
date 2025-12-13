package dev.burgerman.bitelo.model.exception;

import dev.burgerman.bitelo.model.enums.DomainErrorType;

public class UnverifiedUserException extends DomainException {
    public UnverifiedUserException(String message, DomainErrorType errorType) {
        super(message, errorType);
    }
}
