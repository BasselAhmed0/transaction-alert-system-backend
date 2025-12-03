package com.bensystems.transaction_alert_system.dto;

import java.time.LocalDateTime;

/**
 * Generic API response wrapper for all endpoints.
 * Provides a consistent response format with success status, message, data
 * payload, and timestamp.
 */
public record ApiResponse<T>(
                boolean success,
                String message,
                T data,
                LocalDateTime timestamp) {

        /**
         * Factory method for successful responses.
         */
        public static <T> ApiResponse<T> ok(T data, String message) {
                return new ApiResponse<>(true, message, data, LocalDateTime.now());
        }

        /**
         * Factory method for successful responses with default message.
         */
        public static <T> ApiResponse<T> ok(T data) {
                return new ApiResponse<>(true, "Success", data, LocalDateTime.now());
        }

        /**
         * Factory method for error responses.
         */
        public static <T> ApiResponse<T> error(String message) {
                return new ApiResponse<>(false, message, null, LocalDateTime.now());
        }
}
