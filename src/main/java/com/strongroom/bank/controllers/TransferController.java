package com.strongroom.bank.controllers;

import com.strongroom.bank.dto.TransferRequestDto;
import com.strongroom.bank.dto.TransferResponseDto;
import com.strongroom.bank.service.CustomUserDetails;
import com.strongroom.bank.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer/v1")
public class TransferController {
    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransferResponseDto> transfer(Authentication authentication, @RequestHeader("idempotency-key") String idempotencyKey, @Valid @RequestBody TransferRequestDto request) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        TransferResponseDto transfer = transferService.transfer(user.getUserId(), request, idempotencyKey);
        return ResponseEntity.ok().body(transfer);
    }
}
