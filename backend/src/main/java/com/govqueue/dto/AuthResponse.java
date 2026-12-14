package com.govqueue.dto;

import com.govqueue.entity.Role;

public class AuthResponse {

    private String token;
    private Long userId;
    private String name;
    private String email;
    private Role role;
    private String assignedDeskId;

    public AuthResponse() {}

    public AuthResponse(String token, Long userId, String name, String email, Role role, String assignedDeskId) {
        this.token = token;
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.role = role;
        this.assignedDeskId = assignedDeskId;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public String getAssignedDeskId() {
        return assignedDeskId;
    }

    public void setAssignedDeskId(String assignedDeskId) {
        this.assignedDeskId = assignedDeskId;
    }
}
