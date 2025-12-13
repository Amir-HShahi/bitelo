package dev.burgerman.bitelo.model.exception;

import dev.burgerman.bitelo.model.enums.DomainErrorType;

public class UserNotFoundException extends DomainException {
    public UserNotFoundException(String message, DomainErrorType errorType) {
        super(message, errorType);
    }
}
