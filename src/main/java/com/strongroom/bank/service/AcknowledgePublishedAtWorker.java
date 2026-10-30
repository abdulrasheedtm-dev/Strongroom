package com.strongroom.bank.service;

import com.strongroom.bank.entity.OutboxEntity;
import com.strongroom.bank.exception.BadRequestException;
import com.strongroom.bank.repository.OutboxRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AcknowledgePublishedAtWorker {
    private final OutboxRepository outboxRepository;

    public AcknowledgePublishedAtWorker(OutboxRepository outboxRepository) {
        this.outboxRepository = outboxRepository;
    }

    @Transactional
    public void acknowledge(Long outboxId) {
        OutboxEntity entry = outboxRepository.findById(outboxId).orElseThrow(() -> new BadRequestException("No outbox event found with this ID:" + outboxId));
        entry.setPublishedAt(LocalDateTime.now());

    }
}
