package com.lifelink.auth.dto.response;

import com.lifelink.user.model.AccountStatus;
import com.lifelink.user.model.Role;

import java.util.UUID;

public class UserSummaryResponse {

    private UUID id;
    private String email;
    private Role role;
    private String displayName;
    private AccountStatus status;
    private boolean emailVerified;

    public UserSummaryResponse() {
    }

    public UserSummaryResponse(UUID id, String email, Role role, String displayName, AccountStatus status, boolean emailVerified) {
        this.id = id;
        this.email = email;
        this.role = role;
        this.displayName = displayName;
        this.status = status;
        this.emailVerified = emailVerified;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public void setStatus(AccountStatus status) {
        this.status = status;
    }

    public boolean isEmailVerified() {
        return emailVerified;
    }

    public void setEmailVerified(boolean emailVerified) {
        this.emailVerified = emailVerified;
    }
}
