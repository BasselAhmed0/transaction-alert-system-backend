package com.bensystems.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.bensystems.transaction_alert_system.model.User;

/**
 * Simple UserDetails adapter for the application's `User` entity.
 *
 * TODOs:
 * - Extend this class to expose additional fields required by your JWT claims.
 * - Add factory methods like `fromUser(User user)` to centralize mapping logic.
 */
public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String username;
    private final String password;
    private final List<GrantedAuthority> authorities;
    private final boolean active;

    public UserPrincipal(
            Long id,
            String username,
            String password,
            Collection<? extends GrantedAuthority> authorities,
            boolean active) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.authorities = List.copyOf(authorities); // protect immutability
        this.active = active;
    }

    public static UserPrincipal fromUser(User user) {
        // TODO: map roles/enums to GrantedAuthority properly
        var auth = List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
        return new UserPrincipal(user.getId(), user.getUsername(), user.getPassword(), auth,
                Boolean.TRUE.equals(user.getIsActive()));
    }

    public Long getId() {
        return id;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        // User is considered NOT locked if active = true
        return active;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        // User account is enabled in the system
        return active;
    }

}
