package com.strongroom.bank.service;

import com.strongroom.bank.dto.TransferCompletedDto;
import com.strongroom.bank.dto.TransferRequestDto;
import com.strongroom.bank.dto.TransferResponseDto;
import com.strongroom.bank.entity.*;
import com.strongroom.bank.exception.*;
import com.strongroom.bank.repository.*;
import com.strongroom.bank.utility.IdempotencyKeyValidator;
import com.strongroom.bank.utility.PayloadSerializerUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class TransferTransactionWorker {
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;
    private final LedgerRepository ledgerRepository;
    private final OutboxRepository outboxRepository;
    private final PayloadSerializerUtil payloadSerializerUtil;

    public TransferTransactionWorker(UserRepository userRepository, AccountRepository accountRepository, TransferRepository transferRepository, LedgerRepository ledgerRepository, OutboxRepository outboxRepository, PayloadSerializerUtil payloadSerializerUtil) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
        this.ledgerRepository = ledgerRepository;
        this.outboxRepository = outboxRepository;
        this.payloadSerializerUtil = payloadSerializerUtil;
    }

    @Transactional
    public TransferResponseDto transfer(Long userId, TransferRequestDto request, String idempotencyKey) {
        idempotencyKey = IdempotencyKeyValidator.validate(idempotencyKey);
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("No user found with this ID:" + userId));
        if (!user.isEnabled()) {
            throw new DeactivatedUserException("Deactivated users cannot perform transaction");
        }
        Optional<TransferEntity> existingTransfer = transferRepository.findByIdempotencyKey(idempotencyKey);
        AccountEntity senderAccount = accountRepository.findByAccountNumber(request.senderAccountNumber()).orElseThrow(() -> new AccountNotFoundException("No sender account found:" + request.senderAccountNumber()));
        if (!senderAccount.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("Resource not found");
        }
        if (existingTransfer.isPresent()) {
            if (existingTransfer.get().getSenderAccount().getAccountNumber().equals(request.senderAccountNumber()) && existingTransfer.get().getReceiverAccount().getAccountNumber().equals(request.receiverAccountNumber())) {
                if (existingTransfer.get().getAmount().compareTo(request.amount()) == 0) {
                    return new TransferResponseDto(existingTransfer.get().getId(), existingTransfer.get().getSenderAccount().getAccountNumber(), existingTransfer.get().getReceiverAccount().getAccountNumber(), existingTransfer.get().getAmount(), existingTransfer.get().getCreatedAt());
                } else {
                    throw new IdempotencyConflictException("Invalid transaction please try again");
                }
            } else {
                throw new IdempotencyConflictException("Invalid transaction please try again");
            }
        }
        AccountEntity receiverAccount = accountRepository.findByAccountNumber(request.receiverAccountNumber()).orElseThrow(() -> new AccountNotFoundException("No receiver account found:" + request.receiverAccountNumber()));
        if (senderAccount.getId().equals(receiverAccount.getId())) {
            throw new BadRequestException("Invalid transaction destination");
        }
        Long idToLock;
        if (senderAccount.getId() > receiverAccount.getId()) {
            idToLock = receiverAccount.getId();
        } else {
            idToLock = senderAccount.getId();
        }
        AccountEntity senderAccountToUpdate;
        AccountEntity receiverAccountToUpdate;
        if (idToLock.equals(senderAccount.getId())) {
            senderAccountToUpdate = accountRepository.findByIdForUpdate(senderAccount.getId()).orElseThrow(() -> new AccountNotFoundException("No sender account found:" + senderAccount.getId()));
            receiverAccountToUpdate = accountRepository.findByIdForUpdate(receiverAccount.getId()).orElseThrow(() -> new AccountNotFoundException("No receiver account found:" + receiverAccount.getId()));
        } else {
            receiverAccountToUpdate = accountRepository.findByIdForUpdate(receiverAccount.getId()).orElseThrow(() -> new AccountNotFoundException("No receiver account found:" + receiverAccount.getId()));
            senderAccountToUpdate = accountRepository.findByIdForUpdate(senderAccount.getId()).orElseThrow(() -> new AccountNotFoundException("No sender account found:" + senderAccount.getId()));
        }
        if (!senderAccountToUpdate.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("Resource not found");
        }
        if (senderAccountToUpdate.getStatus() != AccountEntity.Status.ACTIVE) {
            throw new BadRequestException("Sender account is not active");
        }
        if (receiverAccountToUpdate.getStatus() != AccountEntity.Status.ACTIVE) {
            throw new BadRequestException("Receiver account is not active");
        }
        if (senderAccountToUpdate.getId().equals(receiverAccountToUpdate.getId())) {
            throw new BadRequestException("Invalid transaction destination");
        }
        if (senderAccountToUpdate.getBalance().compareTo(request.amount()) < 0) {
            throw new BadRequestException("Insufficient balance.");
        }
        BigDecimal updatedBalanceInSenderAccount;
        BigDecimal updatedBalanceInReceiverAccount;
        updatedBalanceInSenderAccount = senderAccountToUpdate.getBalance().subtract(request.amount());
        updatedBalanceInReceiverAccount = receiverAccountToUpdate.getBalance().add(request.amount());
        senderAccountToUpdate.setBalance(updatedBalanceInSenderAccount);
        receiverAccountToUpdate.setBalance(updatedBalanceInReceiverAccount);
        TransferEntity newTransfer = new TransferEntity();
        newTransfer.setSenderAccount(senderAccountToUpdate);
        newTransfer.setReceiverAccount(receiverAccountToUpdate);
        newTransfer.setAmount(request.amount());
        newTransfer.setIdempotencyKey(idempotencyKey);
        transferRepository.saveAndFlush(newTransfer);
        TransferCompletedDto completedTransfer = new TransferCompletedDto(newTransfer.getId(), newTransfer.getSenderAccount().getAccountNumber(), newTransfer.getReceiverAccount().getAccountNumber(), newTransfer.getAmount(), newTransfer.getCreatedAt());
        LedgerEntity senderLedgerUpdate = new LedgerEntity();
        senderLedgerUpdate.setAccount(senderAccountToUpdate);
        senderLedgerUpdate.setTransfer(newTransfer);
        senderLedgerUpdate.setEntryType(LedgerEntity.EntryType.DEBIT);
        senderLedgerUpdate.setAmount(request.amount());
        ledgerRepository.save(senderLedgerUpdate);
        LedgerEntity receiverLedgerUpdate = new LedgerEntity();
        receiverLedgerUpdate.setAccount(receiverAccountToUpdate);
        receiverLedgerUpdate.setTransfer(newTransfer);
        receiverLedgerUpdate.setEntryType(LedgerEntity.EntryType.CREDIT);
        receiverLedgerUpdate.setAmount(request.amount());
        ledgerRepository.save(receiverLedgerUpdate);
        OutboxEntity newOutbox = new OutboxEntity();
        newOutbox.setTransferId(newTransfer.getId());
        newOutbox.setEventType(OutboxEntity.EventType.TRANSFER_COMPLETED);
        newOutbox.setPayload(payloadSerializerUtil.serialize(completedTransfer));
        newOutbox.setPublishedAt(null);
        outboxRepository.save(newOutbox);
        return new TransferResponseDto(newTransfer.getId(), newTransfer.getSenderAccount().getAccountNumber(), newTransfer.getReceiverAccount().getAccountNumber(), newTransfer.getAmount(), newTransfer.getCreatedAt());
    }
}
