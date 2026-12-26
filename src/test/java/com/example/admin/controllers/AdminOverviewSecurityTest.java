package com.example.admin.controllers;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.admin.dto.AdminOverviewResponseDto;
import com.example.admin.services.AdminOverviewService;
import com.example.repository.AppUserRepository;
import com.example.security.JwtAuthenticationFilter;
import com.example.security.JwtService;
import com.example.security.SecurityConfig;

@WebMvcTest(AdminOverviewController.class)
@Import({ SecurityConfig.class, JwtAuthenticationFilter.class })
class AdminOverviewSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminOverviewService adminOverviewService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private AppUserRepository appUserRepository;

    @Test
    void userCannotFetchOverview() throws Exception {
        mockMvc.perform(get("/api/admin/overview")
                        .with(user("user").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanFetchOverview() throws Exception {
        AdminOverviewResponseDto response = new AdminOverviewResponseDto(
                12,
                34,
                56,
                78,
                90,
                List.of(),
                List.of(),
                List.of());

        org.mockito.Mockito.when(adminOverviewService.getOverview())
                .thenReturn(response);

        mockMvc.perform(get("/api/admin/overview")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalUsers").value(12))
                .andExpect(jsonPath("$.totalVideos").value(34))
                .andExpect(jsonPath("$.totalViews").value(56))
                .andExpect(jsonPath("$.comments").value(78))
                .andExpect(jsonPath("$.totalLikes").value(90))
                .andExpect(jsonPath("$.platformActivity").isArray())
                .andExpect(jsonPath("$.recentUsers").isArray())
                .andExpect(jsonPath("$.recentVideos").isArray());
    }
}
