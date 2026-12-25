package com.example.services;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.example.dto.UserRequestDto;
import com.example.dto.UserResponseDto;
import com.example.entity.AppUser;
import com.example.repository.AppUserRepository;

@Service
public class AppUserService {
    private final AppUserRepository appUserRepository;
    private final ProfileStorageService profileStorageService;

    // Helper function
    private void deleteProfileFileQuietly(String profileKey) {
        try {
            profileStorageService.deleteThumnail(profileKey);
        } catch (IOException | RuntimeException ex) {
            Logger.getLogger(getClass().getName()).log(
                    Level.WARNING,
                    "Failed to delete profile image: " + profileKey,ex);
        }
    }

    public AppUserService(AppUserRepository appUserRepository, ProfileStorageService profileStorageService) {
        this.appUserRepository = appUserRepository;
        this.profileStorageService = profileStorageService;
    }

    public AppUser createUser(AppUser userInformation) {
        return appUserRepository.save(userInformation);
    }

    
    @Transactional(rollbackFor = IOException.class)
    public UserResponseDto updateUser(
        UserRequestDto request,
        MultipartFile profileFile,
        Authentication authentication
    ) throws IOException {

        AppUser existingUser = appUserRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not founded"));

        String newProfileKey = null;
        String oldProfileKey = existingUser.getProfileKey();

        try {

            // 1. Save the new profile image if provided
            if (profileFile != null && !profileFile.isEmpty()) {
                newProfileKey = profileStorageService.saveThumbnail(profileFile);
                existingUser.setProfileKey(newProfileKey);
            }

            // Update Username
            if (request.getUsername() != null && !request.getUsername().isBlank()) {
                existingUser.setUsername(request.getUsername());
            }
            // Update Email
            if (request.getEmail() != null && !request.getEmail().isBlank()) {
                existingUser.setEmail(request.getEmail());
            }

            // 4. Save changes to Oracle
            AppUser updateUser = appUserRepository.save(existingUser);

            // 5. Register file cleanup after transaction outcome
            if (newProfileKey != null) {
                String savedNewKey = newProfileKey;
                String savedOldKey = oldProfileKey;

                TransactionSynchronizationManager.registerSynchronization(
                        new TransactionSynchronization() {
                            @Override
                            public void afterCommit() {
                                if (savedOldKey != null && !savedOldKey.equals(savedNewKey)) {
                                    deleteProfileFileQuietly(savedOldKey);
                                }
                            }

                            @Override
                            public void afterCompletion(int status) {
                                if (status != TransactionSynchronization.STATUS_COMMITTED) {
                                    deleteProfileFileQuietly(savedNewKey);
                                }
                            }
                        });
            }

            String profileUrl = updateUser.getId() != null
                    ? "/users/" + updateUser.getId() + "/profile"
                    : null;

            return new UserResponseDto(
                    updateUser.getId(),
                    updateUser.getUsername(),
                    updateUser.getEmail(),
                    profileUrl,
                    updateUser.getRole()
                );

        } catch (IOException | RuntimeException ex) {
            if (newProfileKey != null) {
                try {
                    profileStorageService.deleteThumnail(newProfileKey);
                } catch (IOException cleanupException) {
                    ex.addSuppressed(cleanupException);
                }
            }
            throw ex;
        }
    }

    public List<AppUser> getUsers() {
        return appUserRepository.findAll();
    }

    public AppUser getUser(UUID id) {
        return appUserRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not founded"));
    }

    public void deleteUser(UUID id) {
        appUserRepository.deleteById(id);
    }

    // Load Profile from file
    public org.springframework.core.io.Resource loadProfile(UUID id) throws IOException {
        AppUser user = appUserRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));

        String profileKey = user.getProfileKey();

        if (profileKey == null || profileKey.isBlank()) {
            throw new RuntimeException("Thumbnail not found");
        }

        return profileStorageService.loadProfile(profileKey);
    }

}
