package com.example.admin.services;

import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.admin.dto.AdminUserCreateRequestDto;
import com.example.admin.dto.AdminUserDeleteResponseDto;
import com.example.admin.dto.AdminUserResponseDto;
import com.example.admin.dto.AdminUserRoleRequestDto;
import com.example.entity.AppUser;
import com.example.entity.UserRole;
import com.example.repository.AppUserRepository;

import jakarta.transaction.Transactional;

@Service
public class AdminUserService {

    private static final int MAX_PAGE_SIZE = 100;

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserService(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AdminUserResponseDto createUser(
            AdminUserCreateRequestDto request) {
        if (appUserRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists");
        }

        AppUser user = new AppUser();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setHashedPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole() == null
                ? UserRole.USER
                : request.getRole());

        try {
            return toResponse(appUserRepository.save(user));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists",
                    exception);
        }
    }

    public Page<AdminUserResponseDto> getUsers(
            String search,
            int page,
            int size) {
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be >= 0 and size must be between 1 and 100");
        }

        String keyword = normalizeSearch(search);
        PageRequest pageable = PageRequest.of(
                page,
                size,
                Sort.by("createdAt").descending());

        return appUserRepository.searchUsers(keyword, pageable)
                .map(this::toResponse);
    }

    public AdminUserResponseDto getUser(UUID id) {
        return toResponse(findUser(id));
    }

    @Transactional
    public AdminUserResponseDto changeRole(
            UUID id,
            AdminUserRoleRequestDto request) {
        AppUser user = findUser(id);
        user.setRole(request.getRole());
        return toResponse(appUserRepository.save(user));
    }

    @Transactional
    public AdminUserDeleteResponseDto deleteUser(UUID id) {
        AppUser user = findUser(id);
        try {
            appUserRepository.delete(user);
            appUserRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User cannot be deleted because related records exist",
                    exception);
        }
        return new AdminUserDeleteResponseDto(
                id,
                "User deleted successfully");
    }

    private AppUser findUser(UUID id) {
        return appUserRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));
    }

    private String normalizeSearch(String search) {
        if (search == null || search.isBlank()) {
            return null;
        }
        return search.trim();
    }

    private AdminUserResponseDto toResponse(AppUser user) {
        return new AdminUserResponseDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getProfileKey() == null
                        ? null
                        : "/api/users/" + user.getId() + "/profile",
                user.getRole(),
                user.getCreatedAt());
    }
}
