package com.strongroom.bank.security;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.security.Principal;

@Component
@Slf4j
public class WebSocketAuthenticationInterceptor implements ChannelInterceptor {
    private final JwtDecoder jwtDecoder;

    public WebSocketAuthenticationInterceptor(JwtDecoder jwtDecoder) {
        this.jwtDecoder = jwtDecoder;
    }

    @Override
    public @Nullable Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor header = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (header == null) {
            throw new MessageDeliveryException("Unable to retrieve STOMP headers from message");
        }
        if (StompCommand.CONNECT.equals(header.getCommand())) {
            String authHeader = header.getFirstNativeHeader("Authorization");
            if (authHeader == null) {
                throw new MessageDeliveryException("Unable to retrieve auth header");
            }
            if (!authHeader.startsWith("Bearer ")) {
                throw new MessageDeliveryException("Authorization header must use Bearer authentication");
            }
            String token = authHeader.substring(7);
            if (!StringUtils.hasText(token)) {
                throw new MessageDeliveryException("Invalid token");
            }
            Jwt decodeToken;
            try {
                decodeToken = jwtDecoder.decode(token);
            } catch (JwtException ex) {
                log.error("jwt error-> {}:", ex.getMessage(), ex);
                throw new MessageDeliveryException(message, "Jwt validation failed", ex);
            }
            if (!StringUtils.hasText(decodeToken.getSubject())) {
                throw new MessageDeliveryException("Unable to retrieve subject");
            }
            long userId;
            try {
                userId = Long.parseLong(decodeToken.getSubject());
            } catch (NumberFormatException ex) {
                throw new MessageDeliveryException(message, "Unable to parse subject", ex);
            }
            if (userId <= 0) {
                throw new MessageDeliveryException("Invalid subject");
            }
            Principal principal = () -> String.valueOf(userId);
            header.setUser(principal);
        }
        if (StompCommand.SUBSCRIBE.equals(header.getCommand())) {
            Principal principal = header.getUser();
            if (principal == null) {
                throw new MessageDeliveryException("Unable to extract principal");
            }
            String currentDestination = header.getDestination();
            if (!StringUtils.hasText(currentDestination)) {
                throw new MessageDeliveryException("Unable to retrieve destination");
            }
            if (!currentDestination.equals("/user/queue/notifications")) {
                throw new MessageDeliveryException("Invalid destination");
            }
        }
        return message;
    }
}
