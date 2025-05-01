package com.article.hub.jwtService;

import com.article.hub.entity.UserInfo;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Custom UserDetails implementation for Article Hub application
 * Wraps UserInfo entity for Spring Security integration
 */
public class UserInfoDetails implements UserDetails {

    private static final long serialVersionUID = 1L;  // Added for serialization

    private final String email;
    private final String password;
    private final String status;
    private final List<GrantedAuthority> authorities;

    /**
     * Constructs UserInfoDetails from UserInfo entity
     * @param userInfo the UserInfo entity (must not be null)
     * @throws IllegalArgumentException if userInfo is null
     */
    public UserInfoDetails(UserInfo userInfo) {
        Objects.requireNonNull(userInfo, "UserInfo cannot be null");
        Objects.requireNonNull(userInfo.getEmail(), "Email cannot be null");
        Objects.requireNonNull(userInfo.getPassword(), "Password cannot be null");
        Objects.requireNonNull(userInfo.getStatus(), "Status cannot be null");

        this.email = userInfo.getEmail().toLowerCase().trim();
        this.password = userInfo.getPassword();
        this.status = userInfo.getStatus();
        this.authorities = Collections.unmodifiableList(Collections.emptyList());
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
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        //return Boolean.parseBoolean(status) || "true".equalsIgnoreCase(status);
        //return "true".equalsIgnoreCase(this.status);
        return true;
    }

    /**
     * Returns the user's approval status
     * @return the status string ("true"/"false")
     */
    public String getStatus() {
        return status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserInfoDetails)) return false;
        UserInfoDetails that = (UserInfoDetails) o;
        return email.equals(that.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }

    @Override
    public String toString() {
        return "UserInfoDetails{" +
                "email='" + email + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}