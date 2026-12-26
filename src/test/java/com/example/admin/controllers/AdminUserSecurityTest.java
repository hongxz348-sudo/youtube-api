package com.example.admin.controllers;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.admin.services.AdminUserService;
import com.example.entity.UserRole;
import com.example.repository.AppUserRepository;
import com.example.security.JwtAuthenticationFilter;
import com.example.security.JwtService;
import com.example.security.SecurityConfig;

@WebMvcTest(AdminUserController.class)
@Import({ SecurityConfig.class, JwtAuthenticationFilter.class })
class AdminUserSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminUserService adminUserService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private AppUserRepository appUserRepository;

    @Test
    void userCannotListUsers() throws Exception {
        mockMvc.perform(get("/api/admin/users")
                        .with(user("user").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanChangeRole() throws Exception {
        mockMvc.perform(patch("/api/admin/users/00000000-0000-0000-0000-000000000001/role")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"role":"ADMIN"}
                                """))
                .andExpect(status().isOk());
    }

    @Test
    void adminCanCreateUser() throws Exception {
        mockMvc.perform(post("/api/admin/users")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username":"Alice",
                                  "email":"alice@example.com",
                                  "password":"password123"
                                }
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void adminCanChangeRoleWithLowercaseAdmin() throws Exception {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");

        mockMvc.perform(patch("/api/admin/users/00000000-0000-0000-0000-000000000001/role")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"role":"admin"}
                                """))
                .andExpect(status().isOk());

        verify(adminUserService).changeRole(
                eq(id),
                argThat(request -> request.getRole() == UserRole.ADMIN));
    }

    @Test
    void browserCanPreflightPatchRoleRequest() throws Exception {
        mockMvc.perform(options("/api/admin/users/00000000-0000-0000-0000-000000000001/role")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "PATCH")
                        .header("Access-Control-Request-Headers", "Authorization,Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Access-Control-Allow-Origin",
                        "http://localhost:5173"))
                .andExpect(header().string(
                        "Access-Control-Allow-Methods",
                        org.hamcrest.Matchers.containsString("PATCH")));
    }
}
