package com.strongroom.bank.repository;

import com.strongroom.bank.entity.UserEntity;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByEmail(String email);

    Page<UserEntity> findAllByRole(UserEntity.Role role, Pageable page);

    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("SELECT u.enabled FROM UserEntity u WHERE u.id=:userId")
    Optional<Boolean> findIsEnabled(@Param("userId") Long userId);
}
