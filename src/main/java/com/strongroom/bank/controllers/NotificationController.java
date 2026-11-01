package com.strongroom.bank.controllers;

import com.strongroom.bank.dto.NotificationResponseDto;
import com.strongroom.bank.service.UserNotificationsService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer/v1")
public class NotificationController {
    private final UserNotificationsService userNotificationsService;

    public NotificationController(UserNotificationsService userNotificationsService) {
        this.userNotificationsService = userNotificationsService;
    }

    @GetMapping("/notifications")
    public ResponseEntity<Page<NotificationResponseDto>> getAll(Authentication authentication, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        Page<NotificationResponseDto> notifications = userNotificationsService.getAll(authentication, page, size);
        return ResponseEntity.ok().body(notifications);
    }

    @PatchMapping("/notifications/{notificationId}/read")
    public ResponseEntity<Void> updateNotification(Authentication authentication, @PathVariable("notificationId") Long notificationId) {
        userNotificationsService.updateNotification(authentication, notificationId);
        return ResponseEntity.noContent().build();
    }
}
