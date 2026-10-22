package com.strongroom.bank.service;

import com.strongroom.bank.entity.BootstrapEntity;
import com.strongroom.bank.repository.BootstrapRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class BootstrapStartupService {
    private final BootstrapRepository bootstrapRepository;

    public BootstrapStartupService(BootstrapRepository bootstrapRepository) {
        this.bootstrapRepository = bootstrapRepository;
    }

    @Transactional
    public void initializeBootstrapState() {
        Optional<BootstrapEntity> entity = bootstrapRepository.findById(1L);
        if (entity.isPresent()) {
            return;
        }
        BootstrapEntity bootstrapEntity = new BootstrapEntity();
        bootstrapEntity.setId(1L);
        bootstrapRepository.save(bootstrapEntity);
    }
}
