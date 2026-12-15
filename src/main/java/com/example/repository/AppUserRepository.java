
package com.example.repository;

import java.util.*;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.entity.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {

    Optional<AppUser> findByEmail(String email);
    boolean existsByEmail(String email);

}