package com.strongroom.bank.controllers;

import com.strongroom.bank.dto.*;
import com.strongroom.bank.service.AdminService;
import com.strongroom.bank.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<Page<AdminCustomerResponseDto>> getAllCustomers(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok().body(adminService.getAllCustomers(page, size));
    }

    @GetMapping("/customers/{userId}/accounts")
    public ResponseEntity<Page<AccountResponseDto>> getAllAccounts(@PathVariable("userId") Long userId, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok().body(adminService.getAllAccounts(userId, page, size));
    }

    @GetMapping("/event/stats")
    public ResponseEntity<OutboxEventCountResponse> getEventStats() {
        long published = adminService.publishedEventCount();
        long unpublished = adminService.unpublishedEventCount();
        OutboxEventCountResponse response = new OutboxEventCountResponse(published, unpublished);
        return ResponseEntity.ok().body(response);
    }

    @PatchMapping("/customers/{userId}/status")
    public ResponseEntity<Void> updateCustomerStatus(@PathVariable Long userId, @Valid @RequestBody CustomerStatusUpdateRequestDto request) {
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
