package org.unipi.adopet.service.exception;

/** 403: signed in, but this data belongs to someone else. */
public class ForbiddenException extends BusinessException {

    public ForbiddenException(String message) {
        super(message);
    }
}
