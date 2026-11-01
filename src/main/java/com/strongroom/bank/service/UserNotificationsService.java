package com.strongroom.bank.service;

import com.strongroom.bank.dto.NotificationResponseDto;
import com.strongroom.bank.entity.NotificationEntity;
import com.strongroom.bank.exception.BadRequestException;
import com.strongroom.bank.repository.NotificationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


@Service
public class UserNotificationsService {
    private final NotificationRepository notificationRepository;

    public UserNotificationsService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    private static final int MAX_LIMIT = 100;

    public Page<NotificationResponseDto> getAll(Authentication authentication, int number, int size) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        if (number < 0 || size <= 0 || size > MAX_LIMIT) {
            throw new BadRequestException("Invalid pagination details");
        }
        Pageable page = PageRequest.of(number, size, Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        Page<NotificationEntity> entityList = notificationRepository.findByUser_Id(user.getUserId(), page);
        return entityList.map((notification) -> new NotificationResponseDto(notification.getId(), notification.getTransferId(), notification.getType(), notification.getMessage(), notification.isRead(), notification.getCreatedAt()));
    }

    @Transactional
    public void updateNotification(Authentication authentication, Long notificationId) {
        if (notificationId == null) {
            throw new BadRequestException("Notification ID is required");
        }
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        NotificationEntity notification = notificationRepository.findByUser_IdAndId(user.getUserId(), notificationId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!notification.isRead()) {
            notification.setRead(true);
        }
    }
}
