package com.bensystems.transaction_alert_system.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.bensystems.transaction_alert_system.dto.ChangePasswordRequest;
import com.bensystems.transaction_alert_system.dto.CreateUserRequest;
import com.bensystems.transaction_alert_system.dto.UpdateUserRequest;
import com.bensystems.transaction_alert_system.dto.UserDTO;
import com.bensystems.transaction_alert_system.enums.Role;
import com.bensystems.transaction_alert_system.exception.InvalidCredentialsException;
import com.bensystems.transaction_alert_system.exception.InvalidUserDataException;
import com.bensystems.transaction_alert_system.exception.UserAlreadyExistsException;
import com.bensystems.transaction_alert_system.exception.UserNotFoundException;
import com.bensystems.transaction_alert_system.model.User;
import com.bensystems.transaction_alert_system.repository.UserRepository;
import com.bensystems.transaction_alert_system.service.UserService;

/**
 * Service implementation for user management operations.
 * Handles CRUD operations, account management, authentication-related tasks,
 * and user filtering with full validation and DTO mapping.
 */
@Service
public class UserServiceImpl implements UserService {
    private final ModelMapper modelMapper;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(ModelMapper modelMapper, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.modelMapper = modelMapper;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDTO createUser(CreateUserRequest request) {
        // Validate required fields
        if (request.email() == null || request.email().isBlank()) {
            throw new InvalidUserDataException("Email is required");
        }

        if (request.username() == null || request.username().isBlank()) {
            throw new InvalidUserDataException("Username is required");
        }

        if (request.password() == null || request.password().length() < 6) {
            throw new InvalidUserDataException("Password must be at least 6 characters");
        }

        // Check for duplicates
        if (userRepository.existsByEmail(request.email())) {
            throw new UserAlreadyExistsException("Email already registered");
        }

        if (userRepository.existsByUsername(request.username())) {
            throw new UserAlreadyExistsException("Username already taken");
        }

        // Map and create user
        User user = modelMapper.map(request, User.class);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setIsActive(true);
        user.setAccountLocked(false);
        user.setFailedLoginAttempts(0);
        user.setLockTime(null);
        user.setRole(Role.USER); // Default role

        User savedUser = userRepository.save(user);
        return modelMapper.map(savedUser, UserDTO.class);
    }

    @Override
    public UserDTO getUserById(Long id) {
        if (id == null || id <= 0) {
            throw new InvalidUserDataException("User id must be a positive number");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        return modelMapper.map(user, UserDTO.class);
    }

    @Override
    public List<UserDTO> getAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream()
                .map(user -> modelMapper.map(user, UserDTO.class))
                .toList();
    }

    @Override
    public UserDTO updateUser(Long id, UpdateUserRequest request) {
        // Validate id
        if (id == null || id <= 0) {
            throw new InvalidUserDataException("User id must be a positive number");
        }

        // Fetch user
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        // Check for email uniqueness if being updated
        if (request.email() != null && !request.email().isBlank() && !request.email().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.email())) {
                throw new UserAlreadyExistsException("Email already in use");
            }
            user.setEmail(request.email());
        }

        // Update full name if provided
        if (request.fullName() != null && !request.fullName().isBlank()) {
            user.setFullName(request.fullName());
        }

        // Update role if provided (consider adding admin check in controller)
        if (request.role() != null) {
            user.setRole(request.role());
        }

        // Note: password is NOT updated here; use changePassword instead

        User updatedUser = userRepository.save(user);
        return modelMapper.map(updatedUser, UserDTO.class);
    }

    @Override
    public boolean deleteUser(Long id) {
        // Validate id
        if (id == null || id <= 0) {
            throw new InvalidUserDataException("User id must be a positive number");
        }

        // Fetch user
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        // Soft delete: mark as inactive
        user.setIsActive(false);
        userRepository.save(user);

        return true;
    }

    @Override
    public UserDTO activateUser(Long id) {
        // Validate id
        if (id == null || id <= 0) {
            throw new InvalidUserDataException("User id must be a positive number");
        }

        // Fetch user
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        // Activate and clear lock flags
        user.setIsActive(true);
        user.setAccountLocked(false);
        user.setFailedLoginAttempts(0);
        user.setLockTime(null);

        User activatedUser = userRepository.save(user);
        return modelMapper.map(activatedUser, UserDTO.class);
    }

    @Override
    public UserDTO deactivateUser(Long id) {
        // Validate id
        if (id == null || id <= 0) {
            throw new InvalidUserDataException("User id must be a positive number");
        }

        // Fetch user
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        // Deactivate user
        user.setIsActive(false);

        User deactivatedUser = userRepository.save(user);
        return modelMapper.map(deactivatedUser, UserDTO.class);
    }

    @Override
    public void lockUser(Long id) {
        // Validate id
        if (id == null || id <= 0) {
            throw new InvalidUserDataException("User id must be a positive number");
        }

        // Fetch user
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        // Lock account
        user.setAccountLocked(true);
        user.setLockTime(LocalDateTime.now());

        userRepository.save(user);
    }

    @Override
    public void unlockUser(Long id) {
        // Validate id
        if (id == null || id <= 0) {
            throw new InvalidUserDataException("User id must be a positive number");
        }

        // Fetch user
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        // Unlock account and reset failed attempts
        user.setAccountLocked(false);
        user.setLockTime(null);
        user.setFailedLoginAttempts(0);

        userRepository.save(user);
    }

    @Override
    public UserDTO getUserByUsername(String username) {
        // Validate input
        if (username == null || username.isBlank()) {
            throw new InvalidUserDataException("Username is required");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User with username '" + username + "' not found"));

        return modelMapper.map(user, UserDTO.class);
    }

    @Override
    public boolean existsByEmail(String email) {
        // Validate input
        if (email == null || email.isBlank()) {
            throw new InvalidUserDataException("Email is required");
        }

        return userRepository.existsByEmail(email);
    }

    @Override
    public void resetFailedAttempts(Long id) {
        // Validate id
        if (id == null || id <= 0) {
            throw new InvalidUserDataException("User id must be a positive number");
        }

        // Fetch user
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User with id " + id + " not found"));

        // Reset failed attempts
        user.setFailedLoginAttempts(0);

        userRepository.save(user);
    }

    @Override
    public UserDTO changePassword(Long id, ChangePasswordRequest request) {
        // Validate id
        if (id == null || id <= 0) {
            throw new InvalidUserDataException("User id must be a positive number");
        }

        // Validate request
        if (request.currentPassword() == null || request.currentPassword().isBlank()) {
            throw new InvalidUserDataException("Current password is required");
        }

        if (request.newPassword() == null || request.newPassword().isBlank()) {
            throw new InvalidUserDataException("New password is required");
        }

        if (request.newPassword().length() < 6) {
            throw new InvalidUserDataException("New password must be at least 6 characters");
        }

        // Verify passwords match
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new InvalidUserDataException("New password and confirm password do not match");
        }

        // Fetch user
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User with id " + id + " not found"));

        // Verify current password
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Current password is incorrect");
        }

        // Prevent using same password
        if (passwordEncoder.matches(request.newPassword(), user.getPassword())) {
            throw new InvalidUserDataException("New password must be different from current password");
        }

        // Hash and set new password
        user.setPassword(passwordEncoder.encode(request.newPassword()));

        User updatedUser = userRepository.save(user);
        return modelMapper.map(updatedUser, UserDTO.class);
    }

    @Override
    public List<UserDTO> getUsersByRole(Role role) {
        // Validate input
        if (role == null) {
            throw new InvalidUserDataException("Role is required");
        }

        List<User> users = userRepository.findByRole(role);
        return users.stream()
                .map(user -> modelMapper.map(user, UserDTO.class))
                .toList();
    }

    @Override
    public List<UserDTO> getActiveUsers() {
        List<User> activeUsers = userRepository.findByIsActive(true);
        return activeUsers.stream()
                .map(user -> modelMapper.map(user, UserDTO.class))
                .toList();
    }
}
