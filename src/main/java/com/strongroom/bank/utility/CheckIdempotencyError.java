package com.strongroom.bank.utility;

import com.strongroom.bank.exception.BadRequestException;
import org.springframework.dao.DataIntegrityViolationException;

import java.sql.SQLException;
import java.util.Locale;

public final class CheckIdempotencyError {
    private CheckIdempotencyError() {

    }

    public static boolean check(DataIntegrityViolationException ex) {
        if (ex == null) {
            throw new BadRequestException("Error object not passed");
        }
        Throwable rootCause = ex.getRootCause();
        if (rootCause != null && rootCause instanceof SQLException sqlException) {
            if (sqlException.getErrorCode() == 1062) {
                if (sqlException.getMessage() != null && sqlException.getMessage().toLowerCase(Locale.ROOT).contains("uk_idempotency_key")) {
                    return true;
                }
            }
        }
        return false;
    }
}
