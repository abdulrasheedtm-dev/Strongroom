package com.strongroom.bank.dto;

import com.strongroom.bank.entity.NotificationEntity;

import java.time.LocalDateTime;

public record NotificationResponseDto(Long notificationId, Long referenceId, NotificationEntity.Type type,
                                      String message, boolean isRead, LocalDateTime createdAt) {
}
