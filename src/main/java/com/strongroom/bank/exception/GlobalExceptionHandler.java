package com.strongroom.bank.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    private static final String STATUS_KEY = "status";
    private static final String ERROR_KEY = "error";
    private static final String MESSAGE_KEY = "message";

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleUserAlreadyExistException(UserAlreadyExistsException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put(STATUS_KEY, 409);
        errors.put(ERROR_KEY, "Conflict");
        errors.put(MESSAGE_KEY, ex.getMessage());
        log.warn("User tried to insert an email which already exists: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                             .body(errors);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequestException(BadRequestException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put(STATUS_KEY, 400);
        errors.put(ERROR_KEY, "Bad Request");
        errors.put(MESSAGE_KEY, ex.getMessage());
        log.warn("User sent bad data system works fine: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                             .body(errors);
    }

    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<Map<String, Object>> handleServiceUnavailableException(ServiceUnavailableException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put(STATUS_KEY, 503);
        errors.put(ERROR_KEY, "Service Unavailable");
        errors.put(MESSAGE_KEY, ex.getMessage());
        log.error("The required service is down: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                             .body(errors);
    }

    @ExceptionHandler(TokenExpiredException.class)
    public ResponseEntity<Map<String, Object>> handleTokenExpiredException(TokenExpiredException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put(STATUS_KEY, 401);
        errors.put(ERROR_KEY, "Token Expired");
        errors.put(MESSAGE_KEY, ex.getMessage());
        log.error("The token presented has been expired");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                             .body(errors);
    }

    @ExceptionHandler(TokenReuseDetectedException.class)
    public ResponseEntity<Map<String, Object>> handleTokenReuseDetectionException(TokenReuseDetectedException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put(STATUS_KEY, 401);
        errors.put(ERROR_KEY, "Token Reuse Detected");
        errors.put(MESSAGE_KEY, ex.getMessage());
        log.error("Refresh-token reuse detected. Token family revocation triggered.");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                             .body(errors);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleUserNotFoundException(UserNotFoundException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put(STATUS_KEY, 404);
        errors.put(ERROR_KEY, "User Not Found");
        errors.put(MESSAGE_KEY, ex.getMessage());
        log.error("User not found error: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                             .body(errors);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<Map<String, Object>> handleMissingRequestHeaderException(MissingRequestHeaderException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put(STATUS_KEY, 400);
        errors.put(ERROR_KEY, "Idempotency Key Missing");
        errors.put(MESSAGE_KEY, ex.getMessage());
        log.error("Idempotency Key Missing: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                             .body(errors);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleResponseStatusException(ResponseStatusException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put(STATUS_KEY, 404);
        errors.put(ERROR_KEY, "Resource Not Found");
        errors.put(MESSAGE_KEY, ex.getMessage());
        log.error("Tried to access to resource belonging to other user: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                             .body(errors);
    }


    @ExceptionHandler(DeactivatedUserException.class)
    public ResponseEntity<Map<String, Object>> handleDeactivatedUserException(DeactivatedUserException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put(STATUS_KEY, 403);
        errors.put(ERROR_KEY, "Deactivated User");
        errors.put(MESSAGE_KEY, ex.getMessage());
        log.error("Deactivated user error: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                             .body(errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put(STATUS_KEY, 400);
        errors.put(ERROR_KEY, "Malformed JSON");
        errors.put(MESSAGE_KEY, "Invalid Data");
        log.error("Malformed JSON error: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                             .body(errors);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put(STATUS_KEY, 400);
        errors.put(ERROR_KEY, "Wrong data type");
        errors.put(MESSAGE_KEY, "Invalid Data Type");
        log.error("Type mismatch: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                             .body(errors);
    }


    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put(STATUS_KEY, 405);
        errors.put(ERROR_KEY, "Incorrect method");
        errors.put(MESSAGE_KEY, ex.getMessage());
        log.error("Wrong verb: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                             .body(errors);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNoResourceFoundException(NoResourceFoundException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put(STATUS_KEY, 404);
        errors.put(ERROR_KEY, "No such endpoint exists");
        errors.put(MESSAGE_KEY, "Invalid Endpoint Please Check Again");
        log.error("Unknown endpoint: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                             .body(errors);
    }


    @ExceptionHandler(IdempotencyConflictException.class)
    public ResponseEntity<Map<String, Object>> handleIdempotencyConflictException(IdempotencyConflictException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put(STATUS_KEY, 409);
        errors.put(ERROR_KEY, "Idempotency Conflict");
        errors.put(MESSAGE_KEY, ex.getMessage());
        log.error("Idempotency Conflict Error: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.CONFLICT)
                             .body(errors);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDeniedException(AccessDeniedException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put(STATUS_KEY, 404);
        errors.put(ERROR_KEY, "Resource Unavailable");
        errors.put(MESSAGE_KEY, ex.getMessage());
        log.error("Access Denied Error: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                             .body(errors);
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<Map<String, Object>> handleForbiddenException(ForbiddenException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put(STATUS_KEY, 403);
        errors.put(ERROR_KEY, "Forbidden");
        errors.put(MESSAGE_KEY, ex.getMessage());
        log.error("Access Forbidden Error: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                             .body(errors);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> handleAuthenticationException(AuthenticationException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put(STATUS_KEY, 401);
        errors.put(ERROR_KEY, "Unauthorized");
        errors.put(MESSAGE_KEY, "Invalid email or password");
        log.error("Authentication failed: {}", ex.getClass()
                                                 .getSimpleName());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                             .body(errors);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<Map<String, Object>> handleUnauthorizedException(UnauthorizedException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put(STATUS_KEY, 401);
        errors.put(ERROR_KEY, "Unauthorized");
        errors.put(MESSAGE_KEY, ex.getMessage());
        log.error("Unauthorized Exception: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                             .body(errors);
    }

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleAccountNotFoundException(AccountNotFoundException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put(STATUS_KEY, 404);
        errors.put(ERROR_KEY, "Account Not Found");
        errors.put(MESSAGE_KEY, ex.getMessage());
        log.error("Account not found error: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                             .body(errors);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put(STATUS_KEY, 400);
        errors.put(ERROR_KEY, "Bad Request");
        String message = ex.getBindingResult()
                           .getFieldErrors()
                           .stream()
                           .map((error) -> error.getField() + ":" + error.getDefaultMessage())
                           .findFirst()
                           .orElse("Request validation failed");
        errors.put(MESSAGE_KEY, message);
        log.warn("Invalid inputs: {}", message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                             .body(errors);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGlobalException(Exception ex) {
        Map<String, Object> errors = new HashMap<>();
        errors.put(STATUS_KEY, 500);
        errors.put(ERROR_KEY, "Internal Server Error");
        errors.put(MESSAGE_KEY, "An unexpected error occurred on our end ");
        log.error("Unexcepted server error occurred: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                             .body(errors);
    }

}
