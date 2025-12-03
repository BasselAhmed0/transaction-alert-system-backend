package com.bensystems.transaction_alert_system.service;

import java.util.List;

import com.bensystems.transaction_alert_system.dto.ChangePasswordRequest;
import com.bensystems.transaction_alert_system.dto.CreateUserRequest;
import com.bensystems.transaction_alert_system.dto.UpdateUserRequest;
import com.bensystems.transaction_alert_system.dto.UserDTO;
import com.bensystems.transaction_alert_system.enums.Role;

/**
 * Service interface for user management operations.
 * All methods return DTOs, never entities.
 */
public interface UserService {

    // CRUD Operations
    UserDTO createUser(CreateUserRequest request);

    UserDTO getUserById(Long id);

    List<UserDTO> getAllUsers();

    UserDTO updateUser(Long id, UpdateUserRequest request);

    boolean deleteUser(Long id);

    // Account Control
    UserDTO activateUser(Long id);

    UserDTO deactivateUser(Long id);

    void lockUser(Long id);

    void unlockUser(Long id);

    // Auth / Validation
    UserDTO getUserByUsername(String username);

    boolean existsByEmail(String email);

    void resetFailedAttempts(Long id);

    UserDTO changePassword(Long id, ChangePasswordRequest request);

    // Role Filtering
    List<UserDTO> getUsersByRole(Role role);

    List<UserDTO> getActiveUsers();
}
