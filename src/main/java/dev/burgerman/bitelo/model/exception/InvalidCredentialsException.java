package dev.burgerman.bitelo.model.exception;

import dev.burgerman.bitelo.model.enums.DomainErrorType;

public class InvalidCredentialsException extends DomainException {
    public InvalidCredentialsException(String message, DomainErrorType errorType) {
        super(message, errorType);
    }
}
