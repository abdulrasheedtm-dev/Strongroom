package com.strongroom.bank.service;

import com.strongroom.bank.dto.AccountResponseDto;
import com.strongroom.bank.entity.AccountEntity;
import com.strongroom.bank.entity.UserEntity;
import com.strongroom.bank.exception.BadRequestException;
import com.strongroom.bank.exception.ServiceUnavailableException;
import com.strongroom.bank.exception.UserNotFoundException;
import com.strongroom.bank.repository.AccountRepository;
import com.strongroom.bank.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.List;

@Service
public class AccountService {
    private final UserRepository userRepository;
    private final AccountCreationAttemptService accountCreationAttemptService;
    private final AccountRepository accountRepository;

    public AccountService(UserRepository userRepository, AccountCreationAttemptService accountCreationAttemptService, AccountRepository accountRepository) {
        this.userRepository = userRepository;
        this.accountCreationAttemptService = accountCreationAttemptService;
        this.accountRepository = accountRepository;
    }

    private final int MAX_PAGE_SIZE = 100;

    public AccountResponseDto createAccount(Long userId) {
        if (userId == null) {
            throw new BadRequestException("User ID has not been provided");
        }
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("No user found with this ID:" + userId));
        if (!user.isEnabled()) {
            throw new BadRequestException("Account cannot be created for inactive user");
        }
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                return accountCreationAttemptService.createAccountAttempt(user);
            } catch (DataIntegrityViolationException ex) {
                Throwable rootCause = ex.getRootCause();
                if (rootCause != null && rootCause instanceof SQLException sqlException) {
                    if (sqlException.getErrorCode() == 1062) {
                        continue;
                    }
                }
                throw ex;
            }
        }
        throw new ServiceUnavailableException("The required service is down. Please try again later.");
    }

    public Page<AccountResponseDto> getMyAccounts(Long userId, int pageNumber, int pageSize) {
        if (userId == null) {
            throw new BadRequestException("User ID has not been provided");
        }
        if (pageNumber < 0 || pageSize <= 0) {
            throw new BadRequestException("Invalid page details");
        }
        if (pageSize > MAX_PAGE_SIZE) {
            throw new BadRequestException("Invalid page size");
        }
        Pageable page = PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        Page<AccountEntity> accounts = accountRepository.findByUserId(userId, page);
        return accounts.map(account -> new AccountResponseDto(account.getId(), account.getAccountNumber(), account.getBalance(), account.getStatus().name(), account.getCreatedAt()));
    }
}
