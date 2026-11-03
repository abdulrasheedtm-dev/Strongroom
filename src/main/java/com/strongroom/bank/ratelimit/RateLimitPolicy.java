package com.strongroom.bank.ratelimit;

public record RateLimitPolicy(String keyPrefix, int maxRequests, long windowInSeconds) {
}
