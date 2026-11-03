package com.strongroom.bank.ratelimit;

public record RateLimitErrorResponse(int status, String error, String message) {
}
