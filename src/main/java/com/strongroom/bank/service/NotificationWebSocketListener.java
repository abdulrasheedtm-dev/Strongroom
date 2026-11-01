package com.strongroom.bank.service;

import com.strongroom.bank.event.NotificationDeliveryEvent;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
public class NotificationWebSocketListener {
    private final SimpMessagingTemplate simpMessagingTemplate;

    public NotificationWebSocketListener(SimpMessagingTemplate simpMessagingTemplate) {
        this.simpMessagingTemplate = simpMessagingTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void sendNotification(NotificationDeliveryEvent event) {
        simpMessagingTemplate.convertAndSendToUser(event.notificationDeliveryDto().userId().toString(), "/queue/notifications", event.notificationDeliveryDto());
    }
}
