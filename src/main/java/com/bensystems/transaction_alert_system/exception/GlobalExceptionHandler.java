package com.bensystems.transaction_alert_system.exception;

import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.context.request.WebRequest;

import com.bensystems.transaction_alert_system.dto.ErrorResponse;

import java.time.LocalDateTime;

/**
 * Centralized exception handling for the entire application.
 * All exceptions thrown in controllers are caught here and converted to
 * appropriate HTTP responses using ErrorResponse DTO structure.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handle ResourceNotFoundException (404 - Not Found)
     * Used when: resource by id not found, user not found, alert not found, etc.
     */
    @ExceptionHandler({
            ResourceNotFoundException.class,
            UserNotFoundException.class,
            AlertNotFoundException.class,
            TransactionNotFoundException.class,
            AlertRuleNotFoundException.class
    })
    public ResponseEntity<ErrorResponse> handleNotFound(RuntimeException ex, WebRequest request) {
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage(),
                "NOT_FOUND",
                request.getDescription(false).replace("uri=", ""),
                LocalDateTime.now(),
                null);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    /**
     * Handle BadRequestException and InvalidUserDataException (400 - Bad Request)
     * Used when: invalid input, validation fails, malformed request, etc.
     */
    @ExceptionHandler({
            BadRequestException.class,
            InvalidUserDataException.class
    })
    public ResponseEntity<ErrorResponse> handleBadRequest(RuntimeException ex, WebRequest request) {
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                "BAD_REQUEST",
                request.getDescription(false).replace("uri=", ""),
                LocalDateTime.now(),
                null);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    /**
     * Handle authentication failures (401 - Unauthorized)
     * Used when: invalid credentials, token expired, authentication required, etc.
     */
    @ExceptionHandler({
            UnauthorizedException.class,
            InvalidCredentialsException.class
    })
    public ResponseEntity<ErrorResponse> handleUnauthorized(RuntimeException ex, WebRequest request) {
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                ex.getMessage(),
                "UNAUTHORIZED",
                request.getDescription(false).replace("uri=", ""),
                LocalDateTime.now(),
                null);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    /**
     * Handle ForbiddenException (403 - Forbidden)
     * Used when: user lacks permission to access resource
     */
    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ErrorResponse> handleForbidden(ForbiddenException ex, WebRequest request) {
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.FORBIDDEN.value(),
                ex.getMessage(),
                "FORBIDDEN",
                request.getDescription(false).replace("uri=", ""),
                LocalDateTime.now(),
                null);
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }

    /**
     * Handle conflict exceptions (409 - Conflict)
     * Used when: duplicate user, email already exists, duplicate alert rule, etc.
     */
    @ExceptionHandler({
            UserAlreadyExistsException.class
    })
    public ResponseEntity<ErrorResponse> handleConflict(RuntimeException ex, WebRequest request) {
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                ex.getMessage(),
                "CONFLICT",
                request.getDescription(false).replace("uri=", ""),
                LocalDateTime.now(),
                null);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    /**
     * Generic exception handler (500 - Internal Server Error)
     * Catch-all for unexpected exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, WebRequest request) {
        ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "An unexpected error occurred: " + ex.getMessage(),
                "INTERNAL_SERVER_ERROR",
                request.getDescription(false).replace("uri=", ""),
                LocalDateTime.now(),
                null);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}
