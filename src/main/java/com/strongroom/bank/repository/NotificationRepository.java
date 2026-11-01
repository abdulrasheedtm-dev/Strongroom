package com.strongroom.bank.repository;

import com.strongroom.bank.entity.NotificationEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotificationRepository extends JpaRepository<NotificationEntity, Long> {
    boolean existsByUser_IdAndTransferIdAndType(Long userId, Long transferId, NotificationEntity.Type type);

    Page<NotificationEntity> findByUser_Id(Long userId, Pageable page);

    Optional<NotificationEntity> findByUser_IdAndId(Long userId, Long notificationId);
}
