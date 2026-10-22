package com.strongroom.bank.controllers;

import com.strongroom.bank.dto.AdminBootStrapRequestDto;
import com.strongroom.bank.service.BootstrapAdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/v1")
public class BootstrapController {
    private final BootstrapAdminService bootstrapAdminService;

    public BootstrapController(BootstrapAdminService bootstrapAdminService) {
        this.bootstrapAdminService = bootstrapAdminService;
    }
    @PostMapping("/bootstrap")
    public ResponseEntity<Void> bootstrapAdmin(@Valid @RequestBody AdminBootStrapRequestDto adminBootStrapRequestDto) {
        bootstrapAdminService.bootstrapAdmin(adminBootStrapRequestDto.email(), adminBootStrapRequestDto.password(), adminBootStrapRequestDto.strongRoomSecretKey());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
