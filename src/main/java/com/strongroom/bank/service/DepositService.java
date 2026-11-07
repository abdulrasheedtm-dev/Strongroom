package com.strongroom.bank.service;

import com.strongroom.bank.dto.DepositRequestDto;
import com.strongroom.bank.dto.DepositResponseDto;
import com.strongroom.bank.entity.DepositEntity;
import com.strongroom.bank.exception.BadRequestException;
import com.strongroom.bank.exception.IdempotencyConflictException;
import com.strongroom.bank.repository.DepositRepository;
import com.strongroom.bank.utility.IdempotencyKeyValidator;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.sql.SQLException;
import java.util.Locale;
import java.util.Optional;

@Service
public class DepositService {
    private final DepositTransactionWorker depositTransactionWorker;
    private final DepositRepository depositRepository;

    public DepositService(DepositTransactionWorker depositTransactionWorker, DepositRepository depositRepository) {
        this.depositTransactionWorker = depositTransactionWorker;
        this.depositRepository = depositRepository;
    }

    public DepositResponseDto createDeposit(DepositRequestDto request, String idempotencyKey, Long accountId) {
        try {
            if (request == null || !StringUtils.hasText(idempotencyKey) || accountId == null) {
                throw new BadRequestException("Invalid data");
            }
            return depositTransactionWorker.createDeposit(request, idempotencyKey, accountId);
        } catch (DataIntegrityViolationException ex) {
            Throwable rootCause = ex.getRootCause();
            if (rootCause != null && rootCause instanceof SQLException sqlException) {
                if (sqlException.getErrorCode() == 1062) {
                    if (sqlException.getMessage() != null && sqlException.getMessage().toLowerCase(Locale.ROOT).contains("uk_deposit_idempotency_key")) {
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

