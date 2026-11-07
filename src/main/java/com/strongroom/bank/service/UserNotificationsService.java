package com.strongroom.bank.service;

import com.strongroom.bank.dto.NotificationResponseDto;
import com.strongroom.bank.entity.NotificationEntity;
import com.strongroom.bank.entity.UserEntity;
import com.strongroom.bank.exception.BadRequestException;
import com.strongroom.bank.exception.UserNotFoundException;
import com.strongroom.bank.repository.NotificationRepository;
import com.strongroom.bank.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


@Service
public class UserNotificationsService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public UserNotificationsService(NotificationRepository notificationRepository, UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    private static final int MAX_LIMIT = 100;

    public Page<NotificationResponseDto> getAll(Authentication authentication, int number, int size) {
        Jwt principle = (Jwt) authentication.getPrincipal();
        UserEntity user = userRepository.findById(Long.valueOf(principle.getSubject())).orElseThrow(() -> new UserNotFoundException("No user found with this ID:" + principle.getSubject()));
        if (number < 0 || size <= 0 || size > MAX_LIMIT) {
            throw new BadRequestException("Invalid pagination details");
        }
        Pageable page = PageRequest.of(number, size, Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        Page<NotificationEntity> entityList = notificationRepository.findByUser_Id(user.getId(), page);
        return entityList.map((notification) -> new NotificationResponseDto(notification.getId(), notification.getTransferId(), notification.getType(), notification.getMessage(), notification.isRead(), notification.getCreatedAt()));
    }

    @Transactional
    public void updateNotification(Authentication authentication, Long notificationId) {
        if (notificationId == null) {
            throw new BadRequestException("Notification ID is required");
        }
        Jwt principle = (Jwt) authentication.getPrincipal();
        UserEntity user = userRepository.findById(Long.valueOf(principle.getSubject())).orElseThrow(() -> new UserNotFoundException("No user found with this ID:" + principle.getSubject()));
        NotificationEntity notification = notificationRepository.findByUser_IdAndId(user.getId(), notificationId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!notification.isRead()) {
            notification.setRead(true);
        }
    }
}
