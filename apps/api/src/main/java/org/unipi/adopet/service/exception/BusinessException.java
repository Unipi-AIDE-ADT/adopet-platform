package org.unipi.adopet.service.exception;

/** Parent of every expected error; each subclass maps to one HTTP status. */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
