package com.example.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.*;

@Entity
@Table(name = "app_users")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false,length = 100)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false,length = 255)
    private String hashedPassword;
    
    private String profileKey;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role = UserRole.USER;

    public AppUser() {
    }

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }


    // Setters
    public void setUsername(String username) {
        this.username = username;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public void setProfileKey(String profileKey) {
        this.profileKey = profileKey;
    }
    public void setHashedPassword(String hashedPassword) {
        this.hashedPassword = hashedPassword;
    }
    public void setRole(UserRole role) {
        this.role = role;
    }

    
    // Getters
    public UUID getId() {
        return id;
    }
    public String getUsername() {
        return username;
    }
    public String getProfileKey() {
        return profileKey;
    }
    public String getEmail() {
        return email;
    }
    public String getHashedPassword() {
        return hashedPassword;
    }
    public UserRole getRole() {
        return role;
    }
    public Instant getCreatedAt() {
        return createdAt;
    }
}