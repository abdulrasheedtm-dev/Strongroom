package com.strongroom.bank.exception;

public class InvalidTransferEventException extends RuntimeException {
    public InvalidTransferEventException(String message, Exception exception) {
        super(message, exception);
    }
}
