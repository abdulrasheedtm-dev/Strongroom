package com.strongroom.bank.controllers;

import com.strongroom.bank.dto.DepositRequestDto;
import com.strongroom.bank.dto.DepositResponseDto;
import com.strongroom.bank.service.DepositService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/v1")
public class DepositController {
    private final DepositService depositService;

    public DepositController(DepositService depositService) {
        this.depositService = depositService;
    }

    @PostMapping("/accounts/{accountId}/deposits")
    public ResponseEntity<DepositResponseDto> createDeposit(@PathVariable("accountId") Long accountId, @RequestHeader("Idempotency-Key") String idempotencyKey, @Valid @RequestBody DepositRequestDto requestDto) {
        DepositResponseDto response = depositService.createDeposit(requestDto, idempotencyKey, accountId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
