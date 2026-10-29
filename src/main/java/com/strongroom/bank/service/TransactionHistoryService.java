package com.strongroom.bank.service;

import com.strongroom.bank.dto.TransactionHistoryResponseDto;
import com.strongroom.bank.entity.LedgerEntity;
import com.strongroom.bank.exception.BadRequestException;
import com.strongroom.bank.repository.LedgerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class TransactionHistoryService {
    private final LedgerRepository ledgerRepository;

    public TransactionHistoryService(LedgerRepository ledgerRepository) {
        this.ledgerRepository = ledgerRepository;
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
        return entries.map((entry) -> new TransactionHistoryResponseDto(entry.getId(), entry.getTransfer().getId(), entry.getAccount().getAccountNumber(), entry.getEntryType(), entry.getAmount(), entry.getTransfer().getSenderAccount().getAccountNumber(), entry.getTransfer().getReceiverAccount().getAccountNumber(), entry.getTransfer().getCreatedAt()));

    }
}
