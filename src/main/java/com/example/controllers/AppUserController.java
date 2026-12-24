package com.example.controllers;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.dto.UserRequestDto;
import com.example.dto.UserResponseDto;
import com.example.entity.AppUser;
import com.example.services.AppUserService;

@RestController
@RequestMapping("/api/users")
public class AppUserController {

    private final AppUserService appUserService;

    public AppUserController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @PostMapping
    public ResponseEntity<AppUser> createUser(@RequestBody AppUser user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(appUserService.createUser(user));
    }

    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserResponseDto> updateUser(
            @RequestPart(value = "data" , required = false) UserRequestDto request,
            @RequestPart(value = "profile" , required = false ) MultipartFile profile,
            Authentication authentication) throws IOException {

        return ResponseEntity.ok(appUserService.updateUser(request, profile, authentication));
    }

    @GetMapping
    public ResponseEntity<List<AppUser>> getUsers() {
        return ResponseEntity.ok(appUserService.getUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppUser> getUser(@PathVariable UUID id) {
        return ResponseEntity.ok(appUserService.getUser(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable UUID id) {
        appUserService.deleteUser(id);
        return ResponseEntity.ok("User deleted successfully");
    }

    // Using for load profile from the file
    @GetMapping("/{id}/profile")
    public ResponseEntity<Resource> loadProfile(
            @PathVariable UUID id) throws IOException {

        Resource thumbnail = appUserService.loadProfile(id);

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(thumbnail);
    }

}
