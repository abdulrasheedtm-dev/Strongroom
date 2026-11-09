package com.strongroom.bank.config;

import com.strongroom.bank.exception.InvalidTransferEventException;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConsumerConfig {
    @Bean
    public NewTopic mainTopic() {
        return TopicBuilder.name("strongroom.financial.transaction.completed").partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic dltTopic() {
        return TopicBuilder.name("strongroom.financial.transaction.completed.dlt").partitions(1).replicas(1).build();
    }

    @Bean
    public DeadLetterPublishingRecoverer deadLetterPublishingRecoverer(KafkaTemplate<String, String> payload) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(payload, ((consumerRecord, exception) -> new TopicPartition("strongroom.financial.transaction.completed.dlt", consumerRecord.partition())));
        recoverer.setFailIfSendResultIsError(true);
        return recoverer;
    }

    @Bean
    public FixedBackOff attempts() {
        return new FixedBackOff(2000, 3);
    }

    @Bean
    public DefaultErrorHandler errorHandler(DeadLetterPublishingRecoverer recoverer, FixedBackOff attempts) {
        DefaultErrorHandler handleError = new DefaultErrorHandler(recoverer, attempts);
        handleError.addNotRetryableExceptions(InvalidTransferEventException.class);
        return handleError;
    }
}
