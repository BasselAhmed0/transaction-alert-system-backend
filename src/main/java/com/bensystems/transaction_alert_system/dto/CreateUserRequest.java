package com.bensystems.transaction_alert_system.dto;

import com.bensystems.transaction_alert_system.enums.Role;

public record CreateUserRequest(
        String username,
        String email,
        String password,
        String fullName,
        Role role) {
}
