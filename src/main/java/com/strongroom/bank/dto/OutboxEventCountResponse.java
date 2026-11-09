package com.strongroom.bank.dto;

public record OutboxEventCountResponse(long published, long unpublished) {
}
