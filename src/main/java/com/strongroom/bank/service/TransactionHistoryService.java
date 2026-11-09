package com.strongroom.bank.service;

import com.strongroom.bank.dto.TransactionHistoryResponseDto;
import com.strongroom.bank.entity.*;
import com.strongroom.bank.exception.AccessDeniedException;
import com.strongroom.bank.exception.AccountNotFoundException;
import com.strongroom.bank.exception.BadRequestException;
import com.strongroom.bank.repository.AccountRepository;
import com.strongroom.bank.repository.LedgerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Optional;

@Service
public class TransactionHistoryService {
    private final LedgerRepository ledgerRepository;
    private final AccountRepository accountRepository;

    public TransactionHistoryService(LedgerRepository ledgerRepository, AccountRepository accountRepository) {
        this.ledgerRepository = ledgerRepository;
        this.accountRepository = accountRepository;
    }

    private static final int MAX_PAGE_SIZE = 100;

    public Page<TransactionHistoryResponseDto> transactions(Long userId, int pageNumber, int pageSize) {
        if (userId == null) {
            throw new BadRequestException("User ID is required");
        }
        if (pageNumber < 0 || pageSize <= 0) {
            throw new BadRequestException("Invalid page details");
        }
        if (pageSize > MAX_PAGE_SIZE) {
            throw new BadRequestException("Invalid page size");
        }
        Pageable page = PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        Page<LedgerEntity> entries = ledgerRepository.findByAccount_User_Id(userId, page);
        return entries.map((entry) -> new TransactionHistoryResponseDto(entry.getId(), Optional.ofNullable(entry.getDeposit()).map(DepositEntity::getId).orElse(null), Optional.ofNullable(entry.getTransfer()).map(TransferEntity::getId).orElse(null), Optional.ofNullable(entry.getAccount()).map(AccountEntity::getAccountNumber).orElse(null), entry.getEntryType(), entry.getAmount(), Optional.ofNullable(entry.getTransfer()).map(transferEntity -> transferEntity.getSenderAccount().getAccountNumber()).orElse(null), Optional.ofNullable(entry.getTransfer()).map(transferEntity -> transferEntity.getReceiverAccount().getAccountNumber()).orElse(null), entry.getCreatedAt()));
    }

    public Page<TransactionHistoryResponseDto> getByAccountNumber(UserEntity user, String accountNumber, int pageNumber, int pageSize) {
        if (!StringUtils.hasText(accountNumber)) {
            throw new BadRequestException("Account number is required");
        }
        if (pageNumber < 0 || pageSize <= 0) {
            throw new BadRequestException("Invalid page details");
        }
        if (pageSize > MAX_PAGE_SIZE) {
            throw new BadRequestException("Invalid page size");
        }
        AccountEntity account = accountRepository.findByAccountNumber(accountNumber).orElseThrow(() -> new AccountNotFoundException("No account found with account number:" + accountNumber));
        if (!account.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("Resource Not Found");
        }
        Pageable page = PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        Page<LedgerEntity> entries = ledgerRepository.findByAccountAccountNumber(accountNumber, page);
        return entries.map(entry -> new TransactionHistoryResponseDto(entry.getId(), Optional.ofNullable(entry.getDeposit()).map(DepositEntity::getId).orElse(null), Optional.ofNullable(entry.getTransfer()).map(TransferEntity::getId).orElse(null), Optional.ofNullable(entry.getAccount()).map(AccountEntity::getAccountNumber).orElse(null), entry.getEntryType(), entry.getAmount(), Optional.ofNullable(entry.getTransfer()).map(transferEntity -> transferEntity.getSenderAccount().getAccountNumber()).orElse(null), Optional.ofNullable(entry.getTransfer()).map(transferEntity -> transferEntity.getReceiverAccount().getAccountNumber()).orElse(null), entry.getCreatedAt()));
    }
}
