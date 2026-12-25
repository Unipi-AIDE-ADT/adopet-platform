package org.unipi.adopet.controller;

import static org.assertj.core.api.Assertions.assertThat;

import com.mongodb.MongoException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.unipi.adopet.service.exception.ConflictException;
import org.unipi.adopet.service.exception.NotFoundException;
import org.unipi.adopet.service.exception.TooManyAttemptsException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void mapsBusinessExceptionsToStatuses() {
        assertThat(handler.notFound(new NotFoundException("x")).getStatus()).isEqualTo(404);
        assertThat(handler.conflict(new ConflictException("x")).getStatus()).isEqualTo(409);
        assertThat(handler.tooMany(new TooManyAttemptsException("x")).getStatus()).isEqualTo(429);
        assertThat(handler.conflict(new ConflictException("Already applied")).getDetail()).isEqualTo("Already applied");
    }

    @Test
    void writeConflictIs409AndOtherDatabaseErrorsAre500() {
        MongoException conflict = new MongoException(112, "WriteConflict");
        conflict.addLabel(MongoException.TRANSIENT_TRANSACTION_ERROR_LABEL);
        assertThat(handler.database(new DataIntegrityViolationException("x", conflict)).getStatus()).isEqualTo(409);
        assertThat(handler.database(new DataIntegrityViolationException("x")).getStatus()).isEqualTo(500);
    }
}
