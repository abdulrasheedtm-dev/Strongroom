package com.strongroom.bank;

import com.strongroom.bank.exception.BadRequestException;
import com.strongroom.bank.ratelimit.RateLimitResult;
import com.strongroom.bank.ratelimit.RateLimitService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import static org.mockito.Mockito.*;

import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class RateLimitTest {
    @Mock
    private StringRedisTemplate stringRedisTemplate;
    @InjectMocks
    private RateLimitService rateLimitService;

    @Test
    void unexpectedRedisResponseState() {
        String login = "login";
        long time = 60;
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            rateLimitService.incrementAndGet(login, time);
        });
        assertEquals("Unexpected response from redis rate-limit script", exception.getMessage());
    }

    @Test
    void successState() {
        String login = "login";
        long time = 60;
        when(stringRedisTemplate.execute(any(DefaultRedisScript.class), eq(List.of(login)), eq(String.valueOf(time)))).thenReturn(List.of(1L, 59L));
        RateLimitResult result = rateLimitService.incrementAndGet(login, time);
        assertEquals(1L, result.currentCount());
        assertEquals(59L, result.ttlSeconds());
        verify(stringRedisTemplate, times(1)).execute(any(DefaultRedisScript.class), eq(List.of(login)), eq(String.valueOf(time)));
    }

    @Test
    void blankKeyThrowsBadRequestTest() {
        String login = "";
        long time = 60;
        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            rateLimitService.incrementAndGet(login, time);
        });
        assertEquals("Invalid key or time", exception.getMessage());
        verifyNoInteractions(stringRedisTemplate);
    }

    @Test
    void negativeTimeThrowsBadRequestTest() {
        String login = "hello";
        long time = -10;
        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            rateLimitService.incrementAndGet(login, time);
        });
        assertEquals("Invalid key or time", exception.getMessage());
        verifyNoInteractions(stringRedisTemplate);
    }

    @Test
    void emptyTimeThrowsBadRequestTest() {
        String login = "hello";
        long time = 0;
        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            rateLimitService.incrementAndGet(login, time);
        });
        assertEquals("Invalid key or time", exception.getMessage());
        verifyNoInteractions(stringRedisTemplate);
    }
}
