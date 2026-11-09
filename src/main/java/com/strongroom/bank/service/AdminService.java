package com.strongroom.bank.service;

import com.strongroom.bank.dto.AccountResponseDto;
import com.strongroom.bank.dto.AdminCustomerResponseDto;
import com.strongroom.bank.entity.AccountEntity;
import com.strongroom.bank.entity.UserEntity;
import com.strongroom.bank.exception.AccountNotFoundException;
import com.strongroom.bank.exception.BadRequestException;
import com.strongroom.bank.exception.UserNotFoundException;
import com.strongroom.bank.repository.AccountRepository;
import com.strongroom.bank.repository.OutboxRepository;
import com.strongroom.bank.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final OutboxRepository outboxRepository;

    public AdminService(UserRepository userRepository, AccountRepository accountRepository, OutboxRepository outboxRepository) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.outboxRepository = outboxRepository;
    }

    private final int MAX_PAGE_SIZE = 100;

    public Page<AdminCustomerResponseDto> getAllCustomers(int pageNumber, int pageSize) {
        if (pageNumber < 0 || pageSize <= 0) {
            throw new BadRequestException("Invalid page details");
        }
        if (pageSize > MAX_PAGE_SIZE) {
            throw new BadRequestException("Invalid page size");
        }
        Pageable page = PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Order.desc("id")));
        Page<UserEntity> users = userRepository.findAllByRole(UserEntity.Role.CUSTOMER, page);
        return users.map(customer -> new AdminCustomerResponseDto(customer.getId(), customer.getEmail(), customer.isEnabled()));
    }

    public Page<AccountResponseDto> getAllAccounts(Long userId, int pageNumber, int pageSize) {
        if (userId == null) {
            throw new BadRequestException("User ID has not been provided");
        }
        if (pageNumber < 0 || pageSize <= 0) {
            throw new BadRequestException("Invalid page details");
        }
        if (pageSize > MAX_PAGE_SIZE) {
            throw new BadRequestException("Invalid page size");
        }
        Pageable page = PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Order.desc("id")));
        Page<AccountEntity> accounts = accountRepository.findByUserId(userId, page);
        return accounts.map(account -> new AccountResponseDto(account.getId(), account.getAccountNumber(), account.getBalance(), account.getStatus().name(), account.getCreatedAt()));
    }

    public long unpublishedEventCount() {
        return outboxRepository.countByPublishedAtIsNull();
    }

    public long publishedEventCount() {
        return outboxRepository.countByPublishedAtIsNotNull();
    }

    @Transactional
    public boolean updateCustomerStatus(Long userId, boolean enabled) {
        if (userId == null) {
            throw new BadRequestException("User ID has not been provided");
        }
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("No user with this ID:" + userId));
        boolean isEnabled = user.isEnabled();
        if (user.getRole() == UserEntity.Role.ADMIN) {
            throw new BadRequestException("An Admin cannot be modified through the customer-status endpoint");
        }
        if (isEnabled == enabled) {
            return true;
        }
        user.setEnabled(enabled);
        return true;
    }

    @Transactional
    public void updateAccountStatus(Long accountId, AccountEntity.Status status) {
        if (accountId == null || status == null) {
            throw new BadRequestException("Account ID and status are required");
        }
        AccountEntity account = accountRepository.findById(accountId).orElseThrow(() -> new AccountNotFoundException("No account found with this ID:" + accountId));
        AccountEntity.Status currentStatus = account.getStatus();
        if (currentStatus == AccountEntity.Status.CLOSED && status == AccountEntity.Status.ACTIVE) {
            throw new BadRequestException("A closed account cannot be activated");
        }
        if (currentStatus == AccountEntity.Status.CLOSED && status == AccountEntity.Status.BLOCKED) {
            throw new BadRequestException("A closed account cannot be blocked");
        }
        if (currentStatus == status) {
            return;
        }
        account.setStatus(status);
    }
}
