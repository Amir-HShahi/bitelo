package dev.burgerman.bitelo.model.exception;

import dev.burgerman.bitelo.model.enums.DomainErrorType;

public class RateLimitExceededException extends DomainException {
    public RateLimitExceededException(String message, DomainErrorType errorType) {
        super(message, errorType);
    }
}