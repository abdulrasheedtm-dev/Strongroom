package com.strongroom.bank.repository;

import com.strongroom.bank.entity.AccountEntity;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface AccountRepositoryAtomic extends CrudRepository<AccountEntity, Long> {
    @Modifying
    @Query("UPDATE AccountEntity a SET a.balance=a.balance - :amount WHERE a.accountNumber=:accountNumber AND a.balance>=:amount")
    int decrementAccountBalanceAtomic(@Param("accountNumber") String accountNumber, @Param("amount") BigDecimal amount);

    @Modifying
    @Query("UPDATE AccountEntity a SET a.balance=a.balance + :amount WHERE a.accountNumber=:accountNumber")
    int incrementAccountBalanceAtomic(@Param("accountNumber") String accountNumber, @Param("amount") BigDecimal amount);
}
