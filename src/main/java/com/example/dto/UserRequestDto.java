package com.example.dto;

public class UserRequestDto {
    private String username;
    private String email;
  
    public UserRequestDto(String username , String email) {
        this.username = username;
        this.email = email;
    }

    public String getUsername() {
        return username;
    }


    public String getEmail() {
        return email;
    }
}
