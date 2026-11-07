package com.strongroom.bank.service;

import com.strongroom.bank.dto.DepositRequestDto;
import com.strongroom.bank.dto.DepositResponseDto;
import com.strongroom.bank.dto.FinancialTransactionEvent;
import com.strongroom.bank.entity.*;
import com.strongroom.bank.exception.*;
import com.strongroom.bank.repository.AccountRepository;
import com.strongroom.bank.repository.DepositRepository;
import com.strongroom.bank.repository.LedgerRepository;
import com.strongroom.bank.repository.OutboxRepository;
import com.strongroom.bank.utility.IdempotencyKeyValidator;
import com.strongroom.bank.utility.PayloadSerializerUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class DepositTransactionWorker {
    private final AccountRepository accountRepository;
    private final DepositRepository depositRepository;
    private final LedgerRepository ledgerRepository;
    private final PayloadSerializerUtil payloadSerializerUtil;
    private final OutboxRepository outboxRepository;

    public DepositTransactionWorker(AccountRepository accountRepository, DepositRepository depositRepository, LedgerRepository ledgerRepository, PayloadSerializerUtil payloadSerializerUtil, OutboxRepository outboxRepository) {
        this.accountRepository = accountRepository;
        this.depositRepository = depositRepository;
        this.ledgerRepository = ledgerRepository;
        this.outboxRepository = outboxRepository;
        this.payloadSerializerUtil = payloadSerializerUtil;
    }

    @Transactional
    public DepositResponseDto createDeposit(DepositRequestDto request, String idempotencyKey, Long accountId) {
        idempotencyKey = IdempotencyKeyValidator.validate(idempotencyKey);
        Optional<DepositEntity> existing = depositRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            if (existing.get().getAccount().getId().equals(accountId) && existing.get().getFundingReference().equals(request.fundingReference())) {
                if (request.amount().compareTo(existing.get().getAmount()) == 0) {
                    return new DepositResponseDto(existing.get().getId(), existing.get().getAccount().getAccountNumber(), existing.get().getAmount(), existing.get().getCreatedAt());
                } else {
                    throw new IdempotencyConflictException("Invalid transaction please try again");
                }
            } else {
                throw new IdempotencyConflictException("Invalid transaction please try again");
            }
        }
        AccountEntity userAccountToUpdate = accountRepository.findByIdForUpdate(accountId).orElseThrow(() -> new AccountNotFoundException("No account found for ID:" + accountId));
        Optional<DepositEntity> existingAfterLock = depositRepository.findByIdempotencyKey(idempotencyKey);
        if (existingAfterLock.isPresent()) {
            if (existingAfterLock.get().getAccount().getId().equals(accountId) && existingAfterLock.get().getFundingReference().equals(request.fundingReference())) {
                if (request.amount().compareTo(existingAfterLock.get().getAmount()) == 0) {
                    return new DepositResponseDto(existingAfterLock.get().getId(), existingAfterLock.get().getAccount().getAccountNumber(), existingAfterLock.get().getAmount(), existingAfterLock.get().getCreatedAt());
                } else {
                    throw new IdempotencyConflictException("Invalid transaction please try again");
                }
            } else {
                throw new IdempotencyConflictException("Invalid transaction please try again");
            }
        }
        UserEntity user = userAccountToUpdate.getUser();
        if (!user.isEnabled()) {
            throw new DeactivatedUserException("Deactivated users cannot perform transaction");
        }
        if (userAccountToUpdate.getStatus() != AccountEntity.Status.ACTIVE) {
            throw new BadRequestException("Requested account is inactive");
        }
        BigDecimal updateAmount = userAccountToUpdate.getBalance().add(request.amount());
        userAccountToUpdate.setBalance(updateAmount);
        DepositEntity newDeposit = new DepositEntity(userAccountToUpdate, request.amount(), idempotencyKey, request.fundingReference());
        depositRepository.saveAndFlush(newDeposit);
        LedgerEntity newLedger = new LedgerEntity(userAccountToUpdate, null, newDeposit, LedgerEntity.EntryType.CREDIT, request.amount());
        ledgerRepository.save(newLedger);
        FinancialTransactionEvent newFinanceEvent = new FinancialTransactionEvent(FinancialTransactionEvent.EventType.DEPOSIT_COMPLETED, newDeposit.getId(), null, null, userAccountToUpdate.getAccountNumber(), request.amount(), request.fundingReference(), newDeposit.getCreatedAt());
        OutboxEntity newOutbox = new OutboxEntity(newDeposit.getId(), FinancialTransactionEvent.EventType.DEPOSIT_COMPLETED, payloadSerializerUtil.serialize(newFinanceEvent), null);
        outboxRepository.save(newOutbox);
        return new DepositResponseDto(newDeposit.getId(), userAccountToUpdate.getAccountNumber(), request.amount(), newDeposit.getCreatedAt());
    }
}
