package com.strongroom.bank.controllers;

import com.strongroom.bank.dto.TransferRequestDto;
import com.strongroom.bank.dto.TransferResponseDto;
import com.strongroom.bank.entity.UserEntity;
import com.strongroom.bank.exception.UserNotFoundException;
import com.strongroom.bank.repository.UserRepository;
import com.strongroom.bank.service.CustomUserDetails;
import com.strongroom.bank.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer/v1")
public class TransferController {
    private final TransferService transferService;
    private final UserRepository userRepository;

    public TransferController(TransferService transferService, UserRepository userRepository) {
        this.transferService = transferService;
        this.userRepository = userRepository;
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransferResponseDto> transfer(Authentication authentication, @RequestHeader("idempotency-key") String idempotencyKey, @Valid @RequestBody TransferRequestDto request) {
        Jwt principle = (Jwt) authentication.getPrincipal();
        UserEntity user = userRepository.findById(Long.valueOf(principle.getSubject())).orElseThrow(() -> new UserNotFoundException("No user found with this ID:" + principle.getSubject()));
        TransferResponseDto transfer = transferService.transfer(user.getId(), request, idempotencyKey);
        return ResponseEntity.ok().body(transfer);
    }
}
