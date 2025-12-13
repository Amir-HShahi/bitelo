package dev.burgerman.bitelo.model.exception;

import dev.burgerman.bitelo.model.enums.DomainErrorType;

public class BadRequestException extends DomainException {
    public BadRequestException(String message, DomainErrorType errorType) {
        super(message, errorType);
    }
}
