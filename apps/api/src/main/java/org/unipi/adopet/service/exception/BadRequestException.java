package org.unipi.adopet.service.exception;

/** 400: a rule that annotations on the DTO cannot express. */
public class BadRequestException extends BusinessException {

    public BadRequestException(String message) {
        super(message);
    }
}
