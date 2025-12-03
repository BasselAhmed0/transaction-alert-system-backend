package com.bensystems.transaction_alert_system.controller;

import org.springframework.web.bind.annotation.RestController;
import com.bensystems.transaction_alert_system.dto.ChangePasswordRequest;
import com.bensystems.transaction_alert_system.dto.CreateUserRequest;
import com.bensystems.transaction_alert_system.dto.UpdateUserRequest;
import com.bensystems.transaction_alert_system.dto.UserDTO;
import com.bensystems.transaction_alert_system.dto.ApiResponse;
import com.bensystems.transaction_alert_system.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;

/**
 * User management endpoints (admin only) for CRUD operations and account
 * control.
 * 
 * Beginner TODO guidance for UserController:
 * - This controller manages admin user tasks. For each method:
 * 1) Add @PreAuthorize("hasRole('ADMIN')") at method-level to restrict access.
 * 2) Use @RequestParam for pagination (page,size) and build a Pageable.
 * 3) Use @PathVariable for methods that operate on a specific user id.
 * 4) Use @Valid @RequestBody for create/update requests and add validation
 * annotations to the request DTOs (e.g., @NotBlank, @Email).
 * 5) Always return ApiResponse.ok(data, "message") or ApiResponse.error(msg).
 *
 * Example: create user (already implemented below)
 * - Validate incoming CreateUserRequest with @Valid
 * - Call userService.createUser(request)
 * - Return ResponseEntity.created(location).body(ApiResponse.ok(saved, "User
 * created"))
 *
 * Error handling:
 * - Throw UserAlreadyExistsException from service when duplicate exists.
 * - Throw ResourceNotFoundException for missing IDs.
 * - Implement a @RestControllerAdvice to map these exceptions to
 * ApiResponse.error(...) with proper HTTP status codes.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    // Constructor injection
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserDTO>> getUserById(@PathVariable Long id) {
        UserDTO userDTO = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.ok(userDTO, "User fetched"));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserDTO>>> getAllUsers() {
        List<UserDTO> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.ok(users, "Users fetched"));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserDTO>> createUser(@Valid @RequestBody CreateUserRequest userRequest) {
        UserDTO saved = userService.createUser(userRequest);
        URI location = URI.create("/api/users/" + saved.getId());
        return ResponseEntity.created(location).body(ApiResponse.ok(saved, "User created"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserDTO>> updateUser(@PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest userRequest) {
        UserDTO updatedUser = userService.updateUser(id, userRequest);
        return ResponseEntity.ok(ApiResponse.ok(updatedUser, "User updated"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserDTO>> activateUser(@PathVariable Long id) {
        UserDTO activateUserDTO = userService.activateUser(id);
        return ResponseEntity.ok(ApiResponse.ok(activateUserDTO, "User activated"));
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserDTO>> deactivateUser(@PathVariable Long id) {
        UserDTO deactivateUserDTO = userService.deactivateUser(id);
        return ResponseEntity.ok(ApiResponse.ok(deactivateUserDTO, "User deactivated"));
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<ApiResponse<Void>> changeUserPassword(@PathVariable Long id,
            @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(id, request);
        return ResponseEntity.ok(ApiResponse.ok(null, "Password changed"));
    }

}