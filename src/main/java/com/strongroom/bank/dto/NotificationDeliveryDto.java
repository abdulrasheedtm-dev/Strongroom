package com.strongroom.bank.dto;

import com.strongroom.bank.entity.NotificationEntity;

import java.time.LocalDateTime;

public record NotificationDeliveryDto(Long notificationId, Long userId, Long referenceId, NotificationEntity.Type type,
                                      String message, LocalDateTime createdAt) {
}
