package com.strongroom.bank.service;

import com.strongroom.bank.dto.FinancialTransactionEvent;
import com.strongroom.bank.dto.NotificationDeliveryDto;
import com.strongroom.bank.dto.TransferCompletedDto;
import com.strongroom.bank.entity.AccountEntity;
import com.strongroom.bank.entity.NotificationEntity;
import com.strongroom.bank.entity.UserEntity;
import com.strongroom.bank.event.NotificationDeliveryEvent;
import com.strongroom.bank.exception.AccountNotFoundException;
import com.strongroom.bank.repository.AccountRepository;
import com.strongroom.bank.repository.NotificationRepository;
import com.strongroom.bank.utility.MaskAccountNumber;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationWorkerService {
    private final AccountRepository accountRepository;
    private final NotificationRepository notificationRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    public NotificationWorkerService(AccountRepository accountRepository, NotificationRepository notificationRepository, ApplicationEventPublisher applicationEventPublisher) {
        this.accountRepository = accountRepository;
        this.notificationRepository = notificationRepository;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Transactional
    public void createNotification(FinancialTransactionEvent response) {
        if (response.eventType() == FinancialTransactionEvent.EventType.TRANSFER_COMPLETED) {
            AccountEntity senderAccount = accountRepository.findByAccountNumber(response.senderAccountNumber()).orElseThrow(() -> new AccountNotFoundException("No account with this account number found:" + response.senderAccountNumber()));
            AccountEntity receiverAccount = accountRepository.findByAccountNumber(response.receiverAccountNumber()).orElseThrow(() -> new AccountNotFoundException("No account with this account number found:" + response.receiverAccountNumber()));
            UserEntity sender = senderAccount.getUser();
            UserEntity receiver = receiverAccount.getUser();
            boolean isExitsSender = notificationRepository.existsByUser_IdAndTransferIdAndType(sender.getId(), response.transactionId(), NotificationEntity.Type.TRANSFER_SENT);
            if (!isExitsSender) {
                NotificationEntity newSenderNotification = new NotificationEntity();
                newSenderNotification.setUser(sender);
                newSenderNotification.setTransferId(response.transactionId());
                String formattedAmount = String.format("%.2f", response.amount());
                newSenderNotification.setMessage("You successfully sent ₹" + formattedAmount + " to account ending " + MaskAccountNumber.mask(response.receiverAccountNumber()));
                newSenderNotification.setType(NotificationEntity.Type.TRANSFER_SENT);
                newSenderNotification.setRead(false);
                notificationRepository.save(newSenderNotification);
                NotificationDeliveryDto deliveryDto = new NotificationDeliveryDto(newSenderNotification.getId(), sender.getId(), newSenderNotification.getTransferId(), newSenderNotification.getType(), newSenderNotification.getMessage(), newSenderNotification.getCreatedAt());
                NotificationDeliveryEvent senderEvent = new NotificationDeliveryEvent(deliveryDto);
                applicationEventPublisher.publishEvent(senderEvent);
            }
            boolean isExitsReceiver = notificationRepository.existsByUser_IdAndTransferIdAndType(receiver.getId(), response.transactionId(), NotificationEntity.Type.TRANSFER_RECEIVED);
            if (!isExitsReceiver) {
                NotificationEntity newReceiverNotification = new NotificationEntity();
                newReceiverNotification.setUser(receiver);
                newReceiverNotification.setTransferId(response.transactionId());
                String formattedAmount = String.format("%.2f", response.amount());
                newReceiverNotification.setMessage("You successfully received ₹" + formattedAmount + " from account ending " + MaskAccountNumber.mask(response.senderAccountNumber()));
                newReceiverNotification.setType(NotificationEntity.Type.TRANSFER_RECEIVED);
                newReceiverNotification.setRead(false);
                notificationRepository.save(newReceiverNotification);
                NotificationDeliveryDto deliveryDto = new NotificationDeliveryDto(newReceiverNotification.getId(), receiver.getId(), newReceiverNotification.getTransferId(), newReceiverNotification.getType(), newReceiverNotification.getMessage(), newReceiverNotification.getCreatedAt());
                NotificationDeliveryEvent receiverEvent = new NotificationDeliveryEvent(deliveryDto);
                applicationEventPublisher.publishEvent(receiverEvent);
            }
        }
        if (response.eventType() == FinancialTransactionEvent.EventType.DEPOSIT_COMPLETED) {
            AccountEntity creditedAccount = accountRepository.findByAccountNumber(response.accountNumber()).orElseThrow(() -> new AccountNotFoundException("No account with this account number found:" + response.accountNumber()));
            UserEntity user = creditedAccount.getUser();
            boolean isExitsDeposit = notificationRepository.existsByUser_IdAndTransferIdAndType(user.getId(), response.transactionId(), NotificationEntity.Type.DEPOSIT_COMPLETED);
            if (!isExitsDeposit) {
                NotificationEntity newDepositNotification = new NotificationEntity();
                newDepositNotification.setUser(user);
                newDepositNotification.setTransferId(response.transactionId());
                String formattedAmount = String.format("%.2f", response.amount());
                newDepositNotification.setMessage("Your account has been successfully credited with amount ₹" + formattedAmount + " from " + response.fundingReference());
                newDepositNotification.setType(NotificationEntity.Type.DEPOSIT_COMPLETED);
                newDepositNotification.setRead(false);
                notificationRepository.save(newDepositNotification);
                NotificationDeliveryDto deliveryDto = new NotificationDeliveryDto(newDepositNotification.getId(), user.getId(), newDepositNotification.getTransferId(), newDepositNotification.getType(), newDepositNotification.getMessage(), newDepositNotification.getCreatedAt());
                NotificationDeliveryEvent receiverEvent = new NotificationDeliveryEvent(deliveryDto);
                applicationEventPublisher.publishEvent(receiverEvent);
            }
        }
    }
}
