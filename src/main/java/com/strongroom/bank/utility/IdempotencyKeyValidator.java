package com.strongroom.bank.utility;

import com.strongroom.bank.exception.BadRequestException;
import org.springframework.util.StringUtils;

import java.util.UUID;

public final class IdempotencyKeyValidator {
    private IdempotencyKeyValidator() {

    }

    public static String validate(String key) {
        UUID uuidKey;
        if (!StringUtils.hasText(key)) {
            throw new BadRequestException("Idempotency-key header is required");
        }
        try {
            uuidKey = UUID.fromString(key);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Idempotency key must be a valid UUID");
        }
        if (!uuidKey.toString().equalsIgnoreCase(key)) {
            throw new BadRequestException("Idempotency key must be a valid UUID");
        }
        return key;
    }
}
