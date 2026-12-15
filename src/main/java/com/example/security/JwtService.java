package com.example.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;


@Service
public class JwtService {
    
    private final SecretKey secretKey = Keys.hmacShaKeyFor(
        "my-youtube-project-secret-key-1234567890"
            .getBytes()
    );


    // Token expiration time: 24 hours
    private final long expirationTime = 1000 * 60 * 60 * 24;


     // Generate JWT Token
    public String generateToken(String email) {
        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(secretKey)
                .compact();
    }

    // Extract Email from Token
    public String extractEmail(String token){
        return extractAllClaims(token).getSubject();
    }


    // Check validate Token
    public boolean isTokenValid(String token){
        try{
            extractAllClaims(token);
            return true;
        }catch(Exception e){
            return false;
        }
    }

    // Extract all information from Token
    public Claims extractAllClaims(String token){
         return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
