package com.strongroom.bank;

import com.strongroom.bank.entity.UserEntity;
import com.strongroom.bank.exception.BadRequestException;
import com.strongroom.bank.exception.UserAlreadyExistsException;
import com.strongroom.bank.repository.UserRepository;
import com.strongroom.bank.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static com.strongroom.bank.entity.UserEntity.Role.CUSTOMER;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private UserService userService;
    @Captor
    private ArgumentCaptor<UserEntity> capture;

    @Test
    void successfulSave() {
        String expectedEmail = "test@example.com";
        String providedEmail = "TEST@EXAMPLE.COM  ";
        String rawPassword = "123456";
        String encodedPassword = "hased123456withsalt";
        boolean enabled = false;
        when(userRepository.findByEmail(expectedEmail)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
        userService.createCustomer(providedEmail, rawPassword);
        verify(userRepository, times(1)).findByEmail(expectedEmail);
        verify(passwordEncoder, times(1)).encode(rawPassword);
        verify(userRepository, times(1)).save(capture.capture());
        UserEntity user = capture.getValue();
        assertNotNull(user);
        assertEquals(expectedEmail, user.getEmail());
        assertEquals(encodedPassword, user.getPasswordHash());
        assertEquals(CUSTOMER, user.getRole());
        assertEquals(enabled, user.isEnabled());
    }

    @Test
    void saveFailureDueToDuplicateEmail() {
        String email = "test@example.com";
        String rawPassword = "123456";
        UserEntity user = new UserEntity();
        user.setEmail(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        UserAlreadyExistsException exception = assertThrows(UserAlreadyExistsException.class, () -> {
            userService.createCustomer(email, rawPassword);
        });
        assertEquals("User with this email already exist", exception.getMessage());
        verify(userRepository, times(1)).findByEmail(email);
        verify(passwordEncoder, never()).encode(rawPassword);
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void testBadRequest() {
        String email = null;
        String rawPassword = null;
//        String email="";
//        String rawPassword="";
        BadRequestException exception = assertThrows(BadRequestException.class, () ->
        {
            userService.createCustomer(email, rawPassword);
        });
        assertEquals("Please check the credentials passed", exception.getMessage());
        verify(userRepository, never()).findByEmail(email);
        verify(passwordEncoder, never()).encode(rawPassword);
        verify(userRepository, never()).save(any(UserEntity.class));

    }
}
