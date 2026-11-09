package com.strongroom.bank.repository;

import com.strongroom.bank.entity.LedgerEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LedgerRepository extends JpaRepository<LedgerEntity, Long> {
    List<LedgerEntity> findByAccountId(Long accountId);

    Page<LedgerEntity> findByAccountAccountNumber(String accountNumber, Pageable page);

    Page<LedgerEntity> findByAccount_User_Id(Long userId, Pageable pageable);
}