package com.strongroom.bank.ratelimit;

public record RateLimitResult(long currentCount, long ttlSeconds) {
}
