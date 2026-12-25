package org.unipi.adopet.service.exception;

/** 429: blocked after too many failed sign-ins. */
public class TooManyAttemptsException extends BusinessException {

    public TooManyAttemptsException(String message) {
        super(message);
    }
}
