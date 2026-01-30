package com.example.ebank.dto;

import com.example.ebank.enums.UserRole;

public class AuthResponse {

    private String token;
    private UserRole role;
    private String login;
    private boolean mustChangePassword; // 🔥

    public AuthResponse() {
    }

    public AuthResponse(String token, UserRole role, String login, boolean mustChangePassword) {
        this.token = token;
        this.role = role;
        this.login = login;
        this.mustChangePassword = mustChangePassword;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public boolean isMustChangePassword() {
        return mustChangePassword;
    }

    public void setMustChangePassword(boolean mustChangePassword) {
        this.mustChangePassword = mustChangePassword;
    }
}
