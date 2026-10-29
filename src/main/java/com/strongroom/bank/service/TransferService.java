package com.strongroom.bank.service;

import com.strongroom.bank.dto.TransferRequestDto;
import com.strongroom.bank.dto.TransferResponseDto;

import com.strongroom.bank.entity.AccountEntity;
import com.strongroom.bank.entity.TransferEntity;
import com.strongroom.bank.entity.UserEntity;
import com.strongroom.bank.exception.*;
import com.strongroom.bank.repository.AccountRepository;
import com.strongroom.bank.repository.TransferRepository;
import com.strongroom.bank.repository.UserRepository;
import com.strongroom.bank.utility.CheckIdempotencyError;
import com.strongroom.bank.utility.IdempotencyKeyValidator;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
public class TransferService {
    private final TransferTransactionWorker transferTransactionWorker;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;

    public TransferService(TransferTransactionWorker transferTransactionWorker, UserRepository userRepository, AccountRepository accountRepository, TransferRepository transferRepository) {
        this.transferTransactionWorker = transferTransactionWorker;
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
    }

    public TransferResponseDto transfer(Long userId, TransferRequestDto request, String idempotencyKey) {
        try {
            return transferTransactionWorker.transfer(userId, request, idempotencyKey);
        } catch (DataIntegrityViolationException ex) {
            if (!CheckIdempotencyError.check(ex)) {
                throw ex;
            }
            idempotencyKey = IdempotencyKeyValidator.validate(idempotencyKey);
            UserEntity user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("No user found with this ID:" + userId));
            if (!user.isEnabled()) {
                throw new DeactivatedUserException("Deactivated users cannot perform transaction");
            }
            Optional<TransferEntity> existingTransfer = transferRepository.findByIdempotencyKey(idempotencyKey);
            if (existingTransfer.isPresent()) {
                if (!existingTransfer.get().getSenderAccount().getUser().getId().equals(userId)) {
                    throw new AccessDeniedException("Resource not found");
                }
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
            throw ex;
        }
    }
}

