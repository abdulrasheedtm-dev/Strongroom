package com.strongroom.bank.repository;

import com.strongroom.bank.entity.AccountEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<AccountEntity, Long> {
    Optional<AccountEntity> findByAccountNumber(String accountNumber);
    List<AccountEntity> findByUserId(Long userId);
    @Override
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AccountEntity> findById(Long id);
}
