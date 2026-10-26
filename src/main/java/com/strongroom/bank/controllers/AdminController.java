package com.strongroom.bank.controllers;

import com.strongroom.bank.dto.AccountStatusUpdateRequestDto;
import com.strongroom.bank.dto.AdminCustomerResponseDto;
import com.strongroom.bank.dto.CustomerStatusUpdateRequestDto;
import com.strongroom.bank.dto.NormalAdminCreationRequestDto;
import com.strongroom.bank.service.AdminService;
import com.strongroom.bank.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/v1")
public class AdminController {
    private final AdminService adminService;
    private final UserService userService;

    public AdminController(AdminService adminService, UserService userService) {
        this.adminService = adminService;
        this.userService = userService;
    }

    @GetMapping("/customers")
    public ResponseEntity<List<AdminCustomerResponseDto>> getAllCustomers() {
        return ResponseEntity.ok().body(adminService.getAllCustomers());
    }

    @PatchMapping("/customers/{userId}/status")
    public ResponseEntity<Void> updateCustomerStatus(@PathVariable Long userId, @RequestBody CustomerStatusUpdateRequestDto request) {
        adminService.updateCustomerStatus(userId, request.enabled());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/admins")
    public ResponseEntity<Void> registerAdmin(@Valid @RequestBody NormalAdminCreationRequestDto request) {
        userService.createAdmin(request.email(), request.password());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PatchMapping("/accounts/{accountId}/status")
    public ResponseEntity<Void> updateAccountStatus(@PathVariable Long accountId, @Valid @RequestBody AccountStatusUpdateRequestDto request) {
        adminService.updateAccountStatus(accountId, request.status());
        return ResponseEntity.noContent().build();
    }
}
