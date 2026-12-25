package com.example.admin.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.admin.dto.CategoryRequestDto;
import com.example.admin.dto.CategoryResponseDto;
import com.example.admin.services.CategoryService;
import com.example.repository.AppUserRepository;
import com.example.security.JwtAuthenticationFilter;
import com.example.security.JwtService;
import com.example.security.SecurityConfig;

@WebMvcTest(CategoryController.class)
@Import({ SecurityConfig.class, JwtAuthenticationFilter.class })
class CategorySecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private AppUserRepository appUserRepository;

    @Test
    void guestCanFetchCategories() throws Exception {
        when(categoryService.getAllCategories()).thenReturn(List.of());

        mockMvc.perform(get("/api/admin/categories"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void userCannotCreateCategory() throws Exception {
        mockMvc.perform(post("/api/admin/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Music","description":"Music videos"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanCreateCategory() throws Exception {
        when(categoryService.createCategory(any(CategoryRequestDto.class)))
                .thenReturn(new CategoryResponseDto(
                        null,
                        "Music",
                        "Music videos",
                        null,
                        null));

        mockMvc.perform(post("/api/admin/categories")
                        .with(user("admin").authorities(
                                () -> "ROLE_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Music","description":"Music videos"}
                                """))
                .andExpect(status().isCreated());
    }
}
