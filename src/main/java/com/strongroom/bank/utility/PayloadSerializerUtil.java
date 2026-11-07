package com.strongroom.bank.utility;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.strongroom.bank.dto.FinancialTransactionEvent;
import com.strongroom.bank.exception.ServiceUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public final class PayloadSerializerUtil {
    private final ObjectMapper objectMapper;

    public PayloadSerializerUtil(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String serialize(FinancialTransactionEvent payload) {
        try {
            String serializedPayload = objectMapper.writeValueAsString(payload);
            return serializedPayload;
        } catch (JsonProcessingException ex) {
            log.error("Json error {}:", ex.getMessage(), ex);
            throw new ServiceUnavailableException("Internal service error");
        }
    }
}
