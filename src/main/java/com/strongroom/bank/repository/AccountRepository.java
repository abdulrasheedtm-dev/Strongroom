package com.strongroom.bank.repository;

import com.strongroom.bank.entity.AccountEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<AccountEntity, Long> {
    @Query("Select a FROM AccountEntity a WHERE a.accountNumber= :accountNumber")
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AccountEntity> findByAccountNumberForUpdate(@Param("accountNumber") String accountNumber);

    @EntityGraph(attributePaths = "user")
    Optional<AccountEntity> findByAccountNumber(String accountNumber);

    List<AccountEntity> findByUserId(Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM AccountEntity a WHERE a.id=:accountId")
    Optional<AccountEntity> findByIdForUpdate(@Param("accountId") Long accountId);
}
