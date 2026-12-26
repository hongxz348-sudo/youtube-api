package com.example.admin.dto;

import com.example.entity.UserRole;

import jakarta.validation.constraints.NotNull;

public class AdminUserRoleRequestDto {

    @NotNull
    private UserRole role;

    public AdminUserRoleRequestDto() {
    }

    public AdminUserRoleRequestDto(UserRole role) {
        this.role = role;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }
}
