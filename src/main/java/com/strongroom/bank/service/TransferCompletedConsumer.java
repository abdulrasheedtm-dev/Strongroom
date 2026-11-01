package com.strongroom.bank.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.strongroom.bank.dto.TransferCompletedDto;
import com.strongroom.bank.exception.InvalidTransferEventException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class TransferCompletedConsumer {
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;

    public TransferCompletedConsumer(NotificationService notificationService, ObjectMapper objectMapper) {
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "strongroom.transfer.completed")
    public void consume(String payload) {
        TransferCompletedDto event;
        try {
            event = objectMapper.readValue(payload, TransferCompletedDto.class);
        } catch (JsonProcessingException e) {
            log.error("Invalid Json exception {}:", e.getMessage(), e);
            throw new InvalidTransferEventException("Invalid Json format", e);
        }
        notificationService.createNotification(event);
    }
}
