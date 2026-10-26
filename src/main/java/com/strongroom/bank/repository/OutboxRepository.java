package com.strongroom.bank.repository;

import com.strongroom.bank.entity.OutboxEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxRepository extends JpaRepository<OutboxEntity, Long> {
    List<OutboxEntity> findByPublishedAtIsNull();
}
