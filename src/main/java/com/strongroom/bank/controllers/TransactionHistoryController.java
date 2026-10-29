package com.strongroom.bank.controllers;

import com.strongroom.bank.dto.TransactionHistoryResponseDto;
import com.strongroom.bank.service.CustomUserDetails;
import com.strongroom.bank.service.TransactionHistoryService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer/v1")
public class TransactionHistoryController {
    private final TransactionHistoryService transactionHistoryService;

    public TransactionHistoryController(TransactionHistoryService transactionHistoryService) {
        this.transactionHistoryService = transactionHistoryService;
    }

    @GetMapping("/transactions")
    public ResponseEntity<Page<TransactionHistoryResponseDto>> transactions(Authentication authentication, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        Page<TransactionHistoryResponseDto> transactions = transactionHistoryService.transactions(user.getUserId(), page, size);
        return ResponseEntity.ok().body(transactions);
    }
}
