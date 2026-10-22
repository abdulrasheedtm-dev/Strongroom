package com.strongroom.bank.init;

import com.strongroom.bank.service.BootstrapStartupService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class BootstrapInitializer implements CommandLineRunner {
    private final BootstrapStartupService bootstrapStartupService;

    public BootstrapInitializer(BootstrapStartupService bootstrapStartupService) {
        this.bootstrapStartupService = bootstrapStartupService;
    }

    @Override
    public void run(String... args) throws Exception {
        bootstrapStartupService.initializeBootstrapState();
    }
}
