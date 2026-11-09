package com.strongroom.bank.repository;

import com.strongroom.bank.entity.OutboxEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;


public interface OutboxRepository extends JpaRepository<OutboxEntity, Long> {
    Page<OutboxEntity> findByPublishedAtIsNull(Pageable pageable);

    long countByPublishedAtIsNull();

    long countByPublishedAtIsNotNull();
}
