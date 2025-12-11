package dev.burgerman.bitelo.model.exception;

import dev.burgerman.bitelo.model.enums.DomainErrorType;

public class InvalidPhoneFormat extends DomainException {

    public InvalidPhoneFormat(String message, DomainErrorType errorType) {
        super(message, errorType);
    }
}
