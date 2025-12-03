package com.bensystems.security;

import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.bensystems.transaction_alert_system.model.User;
import com.bensystems.transaction_alert_system.repository.UserRepository;

/**
 * Minimal UserDetailsService implementation that loads a user by username (or
 * email).
 * TODOs:
 * - Add caching for UserDetails where appropriate (e.g., Caffeine/Redis) to
 * reduce DB lookups.
 * - Add logging and metrics for failed lookup attempts.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        Optional<User> userOpt = userRepository.findByUsername(usernameOrEmail);
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByEmail(usernameOrEmail);
        }
        User user = userOpt.orElseThrow(() -> new UsernameNotFoundException("User not found: " + usernameOrEmail));
        return UserPrincipal.fromUser(user);
    }

}
