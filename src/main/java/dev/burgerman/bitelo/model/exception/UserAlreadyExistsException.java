package dev.burgerman.bitelo.model.exception;

import dev.burgerman.bitelo.model.enums.DomainErrorType;

public class UserAlreadyExistsException extends DomainException {
    public UserAlreadyExistsException(String message, DomainErrorType errorType) {
        super(message, errorType);
    }
}
