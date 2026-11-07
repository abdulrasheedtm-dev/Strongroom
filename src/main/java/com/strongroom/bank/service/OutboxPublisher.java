package com.strongroom.bank.service;

import com.strongroom.bank.entity.OutboxEntity;
import com.strongroom.bank.repository.OutboxRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Service
@Slf4j
public class OutboxPublisher {
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final OutboxRepository outboxRepository;
    private final AcknowledgePublishedAtWorker acknowledgePublishedAtWorker;

    public OutboxPublisher(KafkaTemplate<String, String> kafkaTemplate, OutboxRepository outboxRepository, AcknowledgePublishedAtWorker acknowledgePublishedAtWorker) {
        this.kafkaTemplate = kafkaTemplate;
        this.outboxRepository = outboxRepository;
        this.acknowledgePublishedAtWorker = acknowledgePublishedAtWorker;
    }

    @Scheduled(fixedDelay = 5000)
    public void publishPendingEvents() {
        Pageable page = PageRequest.of(0, 50, Sort.by(Sort.Order.asc("createdAt"), Sort.Order.asc("id")));
        Page<OutboxEntity> entries = outboxRepository.findByPublishedAtIsNull(page);

        for (OutboxEntity entry : entries.getContent()) {
            try {
                String kafkaKey = entry.getEventType().name() + ":" + entry.getTransactionId();
                CompletableFuture<SendResult<String, String>> acknowledgement = kafkaTemplate.send("strongroom.financial.transaction.completed", kafkaKey, entry.getPayload());
                acknowledgement.get();
                acknowledgePublishedAtWorker.acknowledge(entry.getId());
            } catch (ExecutionException ex) {
                log.error("Kafka Execution Exception {}:", ex.getMessage(), ex);
                log.error("Failed to publish outbox event ID {}:", entry.getId(), ex);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Kafka Acknowledgment Error {}:", e.getMessage(), e);
                log.error("Interrupted while publish outbox event ID {}:", entry.getId(), e);
                return;
            }

        }

    }
}

