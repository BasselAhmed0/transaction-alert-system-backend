package com.bensystems.transaction_alert_system.dto;

import com.bensystems.transaction_alert_system.enums.Role;

public record UpdateUserRequest(
        String email,
        String fullName,
        Role role) {
}
