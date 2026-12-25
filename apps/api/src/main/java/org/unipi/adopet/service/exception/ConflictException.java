package org.unipi.adopet.service.exception;

/** 409: the request is valid but clashes with the current state (duplicate, no longer pending...). */
public class ConflictException extends BusinessException {

    public ConflictException(String message) {
        super(message);
    }
}
