package com.strongroom.bank.service;

import com.strongroom.bank.dto.FinancialTransactionEvent;
import com.strongroom.bank.dto.TransferRequestDto;
import com.strongroom.bank.dto.TransferResponseDto;
import com.strongroom.bank.entity.*;
import com.strongroom.bank.exception.*;
import com.strongroom.bank.repository.*;
import com.strongroom.bank.utility.IdempotencyKeyValidator;
import com.strongroom.bank.utility.PayloadSerializerUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class TransferTransactionWorker {
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;
    private final LedgerRepository ledgerRepository;
    private final OutboxRepository outboxRepository;
    private final PayloadSerializerUtil payloadSerializerUtil;
    private final AccountRepositoryAtomic atomicAccountRepository;

    public TransferTransactionWorker(UserRepository userRepository, AccountRepository accountRepository, TransferRepository transferRepository, LedgerRepository ledgerRepository, OutboxRepository outboxRepository, PayloadSerializerUtil payloadSerializerUtil, AccountRepositoryAtomic atomicAccountRepository) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
        this.ledgerRepository = ledgerRepository;
        this.outboxRepository = outboxRepository;
        this.payloadSerializerUtil = payloadSerializerUtil;
        this.atomicAccountRepository = atomicAccountRepository;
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
            senderAccountToUpdate = accountRepository.findByIdForUpdateIfEnoughBalance(senderAccount.getId(), request.amount()).orElseThrow(() -> new BadRequestException("Insufficient balance."));
            receiverAccountToUpdate = accountRepository.findByIdForUpdate(receiverAccount.getId()).orElseThrow(() -> new AccountNotFoundException("No receiver account found:" + receiverAccount.getId()));
        } else {
            receiverAccountToUpdate = accountRepository.findByIdForUpdate(receiverAccount.getId()).orElseThrow(() -> new AccountNotFoundException("No receiver account found:" + receiverAccount.getId()));
            senderAccountToUpdate = accountRepository.findByIdForUpdateIfEnoughBalance(senderAccount.getId(), request.amount()).orElseThrow(() -> new BadRequestException("Insufficient balance."));
        }
        UserEntity userAfterLock = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("No user found with this ID:" + userId));
        if (!userAfterLock.isEnabled()) {
            throw new DeactivatedUserException("Deactivated users cannot perform transaction");
        }
        Optional<TransferEntity> existingTransferAfterLock = transferRepository.findByIdempotencyKey(idempotencyKey);
        AccountEntity senderAccountAfterLock = accountRepository.findByAccountNumber(request.senderAccountNumber()).orElseThrow(() -> new AccountNotFoundException("No sender account found:" + request.senderAccountNumber()));
        if (!senderAccountAfterLock.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("Resource not found");
        }
        if (existingTransferAfterLock.isPresent()) {
            if (existingTransferAfterLock.get().getSenderAccount().getAccountNumber().equals(request.senderAccountNumber()) && existingTransferAfterLock.get().getReceiverAccount().getAccountNumber().equals(request.receiverAccountNumber())) {
                if (existingTransferAfterLock.get().getAmount().compareTo(request.amount()) == 0) {
                    return new TransferResponseDto(existingTransferAfterLock.get().getId(), existingTransferAfterLock.get().getSenderAccount().getAccountNumber(), existingTransferAfterLock.get().getReceiverAccount().getAccountNumber(), existingTransferAfterLock.get().getAmount(), existingTransferAfterLock.get().getCreatedAt());
                } else {
                    throw new IdempotencyConflictException("Invalid transaction please try again");
                }
            } else {
                throw new IdempotencyConflictException("Invalid transaction please try again");
            }
        }
        if (!senderAccountToUpdate.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("Resource not found");
        }
        AccountEntity.Status currentSenderStatus = accountRepository.findStatusForUpdate(senderAccountToUpdate.getId()).orElseThrow(() -> new AccountNotFoundException("No sender account found:" + senderAccountToUpdate.getId()));
        if (currentSenderStatus != AccountEntity.Status.ACTIVE) {
            throw new BadRequestException("Sender account is not active");
        }
        AccountEntity.Status currentReceiverStatus = accountRepository.findStatusForUpdate(receiverAccountToUpdate.getId()).orElseThrow(() -> new AccountNotFoundException("No receiver account found:" + receiverAccountToUpdate.getId()));
        if (currentReceiverStatus != AccountEntity.Status.ACTIVE) {
            throw new BadRequestException("Receiver account is not active");
        }
        if (senderAccountToUpdate.getId().equals(receiverAccountToUpdate.getId())) {
            throw new BadRequestException("Invalid transaction destination");
        }
        int accountDebited = atomicAccountRepository.decrementAccountBalanceAtomic(request.senderAccountNumber(), request.amount());
        if (accountDebited == 0) {
            throw new BadRequestException("Insufficient balance");
        }
        int accountCredited = atomicAccountRepository.incrementAccountBalanceAtomic(request.receiverAccountNumber(), request.amount());
        if (accountCredited == 0) {
            throw new AccountNotFoundException("Transfer failed. No receiver account found:");
        }
        TransferEntity newTransfer = new TransferEntity();
        newTransfer.setSenderAccount(senderAccountToUpdate);
        newTransfer.setReceiverAccount(receiverAccountToUpdate);
        newTransfer.setAmount(request.amount());
        newTransfer.setIdempotencyKey(idempotencyKey);
        transferRepository.saveAndFlush(newTransfer);
        FinancialTransactionEvent financialTransactionEvent = new FinancialTransactionEvent(FinancialTransactionEvent.EventType.TRANSFER_COMPLETED, newTransfer.getId(), newTransfer.getSenderAccount().getAccountNumber(), newTransfer.getReceiverAccount().getAccountNumber(), null, newTransfer.getAmount(), null, newTransfer.getCreatedAt());
        LedgerEntity senderLedgerUpdate = new LedgerEntity(senderAccountToUpdate, newTransfer, null, LedgerEntity.EntryType.DEBIT, request.amount());
        ledgerRepository.save(senderLedgerUpdate);
        LedgerEntity receiverLedgerUpdate = new LedgerEntity(receiverAccountToUpdate, newTransfer, null, LedgerEntity.EntryType.CREDIT, request.amount());
        ledgerRepository.save(receiverLedgerUpdate);
        OutboxEntity newOutbox = new OutboxEntity(newTransfer.getId(), FinancialTransactionEvent.EventType.TRANSFER_COMPLETED, payloadSerializerUtil.serialize(financialTransactionEvent), null);
        outboxRepository.save(newOutbox);
        return new TransferResponseDto(newTransfer.getId(), newTransfer.getSenderAccount().getAccountNumber(), newTransfer.getReceiverAccount().getAccountNumber(), newTransfer.getAmount(), newTransfer.getCreatedAt());
    }
}
