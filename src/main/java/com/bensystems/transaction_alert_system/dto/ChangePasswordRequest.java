package com.bensystems.transaction_alert_system.dto;

public record ChangePasswordRequest(
        String currentPassword,
        String newPassword,
        String confirmPassword) {
}
