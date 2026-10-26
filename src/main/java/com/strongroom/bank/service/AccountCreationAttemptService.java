package com.strongroom.bank.service;

import com.strongroom.bank.dto.AccountResponseDto;
import com.strongroom.bank.entity.AccountEntity;
import com.strongroom.bank.entity.UserEntity;
import com.strongroom.bank.repository.AccountRepository;
import com.strongroom.bank.utility.AccountNumberGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AccountCreationAttemptService {
    private final AccountRepository accountRepository;
    private final AccountNumberGenerator accountNumberGenerator;

    public AccountCreationAttemptService(AccountRepository accountRepository, AccountNumberGenerator accountNumberGenerator) {
        this.accountRepository = accountRepository;
        this.accountNumberGenerator = accountNumberGenerator;
    }

    @Transactional
    public AccountResponseDto createAccountAttempt(UserEntity user) {
        AccountEntity account = new AccountEntity();
        String accountNumber = accountNumberGenerator.generate();
        account.setUser(user);
        account.setAccountNumber(accountNumber);
        account.setBalance(BigDecimal.ZERO);
        account.setStatus(AccountEntity.Status.ACTIVE);
        accountRepository.save(account);
        return new AccountResponseDto(account.getId(), account.getAccountNumber(), account.getBalance(), account.getStatus().name(), account.getCreatedAt());
    }
}
