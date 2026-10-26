package com.strongroom.bank.service;

import com.strongroom.bank.dto.AdminCustomerResponseDto;
import com.strongroom.bank.entity.AccountEntity;
import com.strongroom.bank.entity.UserEntity;
import com.strongroom.bank.exception.AccountNotFoundException;
import com.strongroom.bank.exception.BadRequestException;
import com.strongroom.bank.exception.UserNotFoundException;
import com.strongroom.bank.repository.AccountRepository;
import com.strongroom.bank.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;

    public AdminService(UserRepository userRepository, AccountRepository accountRepository) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
    }

    public List<AdminCustomerResponseDto> getAllCustomers() {
        List<UserEntity> users = userRepository.findAllByRole(UserEntity.Role.CUSTOMER);
        return users.stream()
                .map(customer -> new AdminCustomerResponseDto(customer.getId(), customer.getEmail(), customer.isEnabled()))
                .toList();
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
