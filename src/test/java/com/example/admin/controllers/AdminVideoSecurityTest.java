package com.example.admin.controllers;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.admin.services.AdminVideoService;
import com.example.repository.AppUserRepository;
import com.example.repository.VideoRepository;
import com.example.security.JwtAuthenticationFilter;
import com.example.security.JwtService;
import com.example.security.SecurityConfig;

@WebMvcTest(AdminVideoController.class)
@Import({ SecurityConfig.class, JwtAuthenticationFilter.class })
class AdminVideoSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminVideoService adminVideoService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private AppUserRepository appUserRepository;

    @MockitoBean
    private VideoRepository videoRepository;

    @Test
    void userCannotListVideos() throws Exception {
        mockMvc.perform(get("/api/admin/videos")
                        .with(user("user").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanListVideos() throws Exception {
        mockMvc.perform(get("/api/admin/videos")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void adminCanChangeVisibility() throws Exception {
        mockMvc.perform(patch("/api/admin/videos/00000000-0000-0000-0000-000000000001/visibility")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"visibility":"PRIVATE"}
                                """))
                .andExpect(status().isOk());
    }
}
