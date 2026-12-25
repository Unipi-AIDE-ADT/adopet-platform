package org.unipi.adopet.service.exception;

/** 401: wrong email or password. */
public class UnauthorizedException extends BusinessException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
