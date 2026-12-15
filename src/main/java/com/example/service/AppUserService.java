package com.example.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.example.entity.AppUser;
import com.example.repository.AppUserRepository;

@Service 
public class AppUserService {
    private final AppUserRepository appUserRepository;

    public AppUserService(AppUserRepository appUserRepository){
        this.appUserRepository = appUserRepository;
    }

    public AppUser createUser(AppUser userInformation){
        return appUserRepository.save(userInformation);
    }

    public List<AppUser> getUsers(){
        return appUserRepository.findAll();
    }

    public AppUser getUser(UUID id){
        return appUserRepository.findById(id)
        .orElseThrow(()->new RuntimeException("User not founded"));
    }

    public void deleteUser(UUID id) {
        appUserRepository.deleteById(id);
    }
}
