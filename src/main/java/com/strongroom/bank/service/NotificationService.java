package com.strongroom.bank.service;

import com.strongroom.bank.dto.FinancialTransactionEvent;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.Locale;

@Service
public class NotificationService {
    private final NotificationWorkerService notificationWorkerService;

    public NotificationService(NotificationWorkerService notificationWorkerService) {
        this.notificationWorkerService = notificationWorkerService;
    }

    private static final int MAX_ATTEMPTS = 2;

    public void createNotification(FinancialTransactionEvent response) {
        for (int i = 0; i < MAX_ATTEMPTS; i++) {
            try {
                notificationWorkerService.createNotification(response);
            } catch (DataIntegrityViolationException ex) {
                Throwable rootCause = ex.getRootCause();
                if (rootCause != null && rootCause instanceof SQLException sqlException) {
                    if (sqlException.getErrorCode() == 1062) {
                        if (sqlException.getMessage() != null && sqlException.getMessage().toLowerCase(Locale.ROOT).contains("uk_transfer_type")) {
                            if (i < MAX_ATTEMPTS - 1) {
                                continue;
                            } else {
                                throw ex;
                            }
                        }
                    }
                }
                throw ex;
            }
        }
    }
}

