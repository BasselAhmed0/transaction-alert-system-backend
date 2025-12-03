package com.bensystems.transaction_alert_system.exception;

public class UserNotFoundException extends RuntimeException {
    public static final String MESSAGE = "User with id %d not found";

    public UserNotFoundException(Long id) {
        super(String.format(MESSAGE, id));
    }

    public UserNotFoundException(String message) {
        super(message);
    }

    public UserNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

}
