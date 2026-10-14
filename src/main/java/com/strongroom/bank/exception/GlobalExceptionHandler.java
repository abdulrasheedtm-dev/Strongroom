package com.strongroom.bank.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<Map<String,Object>>handleUserAlreadyExistException(UserAlreadyExistsException ex)
    {
            Map<String,Object> errors=new HashMap<>();
            errors.put("status",409);
            errors.put("error","Conflict");
            errors.put("message",ex.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(errors);
    }
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Map<String,Object>> handleBadRequestException(BadRequestException ex)
    {
        Map<String,Object> errors=new HashMap<>();
        errors.put("status",400);
        errors.put("error","Bad Request");
        errors.put("message",ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }
    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<Map<String,Object>> handleServiceUnavailableException(ServiceUnavailableException ex)
    {
        Map<String,Object> errors=new HashMap<>();
        errors.put("status",503);
        errors.put("error","Service Unavailable");
        errors.put("message",ex.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(errors);
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String,Object>> handleGlobalException(Exception ex)
    {
        Map<String,Object> errors=new HashMap<>();
        errors.put("status",500);
        errors.put("error","Internal Server Error");
        errors.put("message","An unexpected error occurred on our end ");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errors);
    }
}
