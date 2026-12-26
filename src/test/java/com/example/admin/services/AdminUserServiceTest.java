package com.example.admin.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.example.admin.dto.AdminUserDeleteResponseDto;
import com.example.admin.dto.AdminUserCreateRequestDto;
import com.example.admin.dto.AdminUserResponseDto;
import com.example.admin.dto.AdminUserRoleRequestDto;
import com.example.entity.AppUser;
import com.example.entity.UserRole;
import com.example.repository.AppUserRepository;

class AdminUserServiceTest {

    private final AppUserRepository appUserRepository =
            mock(AppUserRepository.class);
    private final PasswordEncoder passwordEncoder =
            mock(PasswordEncoder.class);
    private final AdminUserService service =
            new AdminUserService(appUserRepository, passwordEncoder);

    @Test
    void createsUserWithEncodedPassword() {
        AdminUserCreateRequestDto request = new AdminUserCreateRequestDto(
                "Alice",
                "alice@example.com",
                "password123",
                null);
        AppUser savedUser = mock(AppUser.class);

        when(passwordEncoder.encode("password123")).thenReturn("encoded");
        when(appUserRepository.save(any(AppUser.class))).thenReturn(savedUser);
        when(savedUser.getUsername()).thenReturn("Alice");
        when(savedUser.getEmail()).thenReturn("alice@example.com");
        when(savedUser.getRole()).thenReturn(UserRole.USER);

        AdminUserResponseDto response = service.createUser(request);

        verify(appUserRepository).save(argThat(user ->
                user.getUsername().equals("Alice")
                        && user.getEmail().equals("alice@example.com")
                        && user.getHashedPassword().equals("encoded")
                        && user.getRole() == UserRole.USER));
        assertEquals("Alice", response.username());
        assertEquals(UserRole.USER, response.role());
    }

    @Test
    void searchesUsersAndReturnsProfileUrl() {
        AppUser user = mock(AppUser.class);
        UUID id = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-12-26T10:00:00Z");

        when(user.getId()).thenReturn(id);
        when(user.getUsername()).thenReturn("Alice");
        when(user.getEmail()).thenReturn("alice@example.com");
        when(user.getProfileKey()).thenReturn("profile.jpg");
        when(user.getRole()).thenReturn(UserRole.USER);
        when(user.getCreatedAt()).thenReturn(createdAt);
        when(appUserRepository.searchUsers(
                eq("alice"),
                any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(user)));

        AdminUserResponseDto response = service
                .getUsers(" alice ", 0, 10)
                .getContent()
                .getFirst();

        assertEquals("Alice", response.username());
        assertEquals("/api/users/" + id + "/profile", response.profileUrl());
        assertEquals(UserRole.USER, response.role());
    }

    @Test
    void changesUserRole() {
        UUID id = UUID.randomUUID();
        AppUser user = mock(AppUser.class);

        when(appUserRepository.findById(id)).thenReturn(Optional.of(user));
        when(appUserRepository.save(user)).thenReturn(user);
        when(user.getRole()).thenReturn(UserRole.ADMIN);

        AdminUserResponseDto response = service.changeRole(
                id,
                new AdminUserRoleRequestDto(UserRole.ADMIN));

        verify(user).setRole(UserRole.ADMIN);
        assertEquals(UserRole.ADMIN, response.role());
    }

    @Test
    void deletesExistingUserAndReturnsResult() {
        UUID id = UUID.randomUUID();
        AppUser user = mock(AppUser.class);

        when(appUserRepository.findById(id)).thenReturn(Optional.of(user));

        AdminUserDeleteResponseDto response = service.deleteUser(id);

        verify(appUserRepository).delete(user);
        assertEquals(id, response.id());
        assertEquals("User deleted successfully", response.message());
    }

    @Test
    void returnsNotFoundForMissingUser() {
        UUID id = UUID.randomUUID();
        when(appUserRepository.findById(id)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.getUser(id));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}
