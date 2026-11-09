package com.strongroom.bank.repository;

import com.strongroom.bank.entity.AccountEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<AccountEntity, Long> {
    @Query("Select a FROM AccountEntity a WHERE a.accountNumber= :accountNumber")
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AccountEntity> findByAccountNumberForUpdate(@Param("accountNumber") String accountNumber);

    @EntityGraph(attributePaths = "user")
    Optional<AccountEntity> findByAccountNumber(String accountNumber);

    Page<AccountEntity> findByUserId(Long userId, Pageable page);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM AccountEntity a WHERE a.id=:accountId")
    Optional<AccountEntity> findByIdForUpdate(@Param("accountId") Long accountId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM AccountEntity a WHERE a.id=:accountId AND a.balance>=:requiredAmount")
    Optional<AccountEntity> findByIdForUpdateIfEnoughBalance(@Param("accountId") Long accountId, @Param("requiredAmount") BigDecimal requiredAmount);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a.status FROM AccountEntity a WHERE a.id=:accountId")
    Optional<AccountEntity.Status> findStatusForUpdate(@Param("accountId") Long accountId);
}
