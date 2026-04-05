package com.example.task_service.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.security.Key;

@Service
public class JwtService {
    @Value("${jwt.secret}")
    private String secret;
    private Key getSignKey(){
        return Keys.hmacShaKeyFor(secret.getBytes());
    }

    public Claims extractClaims(String token){
        return Jwts.parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String extractUsername(String token){
        return extractClaims(token).getSubject();
    }

    public String extractRole(String token){
        return extractClaims(token).get("role", String.class);
    }

    public Long extractUserId(String token){
        return extractClaims(token).get("userId", Long.class);
    }

    public boolean validateToken(String token){
        try{
            extractClaims(token);
            return true;
        }
        catch(Exception exception){
            System.out.println("JWT validation failed: ");
            exception.printStackTrace();
            return false;
        }
    }
}
