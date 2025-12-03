package com.bensystems.transaction_alert_system.dto;

import com.bensystems.transaction_alert_system.enums.Role;

public record UserDTO(Long id, String username, String email, String fullName, Role role, boolean isActive) {

    public String getId() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getId'");
    }
}
