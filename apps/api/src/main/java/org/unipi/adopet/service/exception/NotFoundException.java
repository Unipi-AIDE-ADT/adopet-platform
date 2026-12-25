package org.unipi.adopet.service.exception;

/** 404 */
public class NotFoundException extends BusinessException {

    public NotFoundException(String message) {
        super(message);
    }
}
