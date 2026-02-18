package dev.burgerman.bitelo.model.exception;

import dev.burgerman.bitelo.model.enums.DomainErrorType;

public class NotFoundException extends DomainException {
    public NotFoundException(String message, DomainErrorType errorType) {
        super(message, errorType);
    }
    
}
