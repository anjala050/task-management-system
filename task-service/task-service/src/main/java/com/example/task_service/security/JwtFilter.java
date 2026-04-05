package com.example.task_service.security;

import com.example.task_service.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

public class JwtFilter extends OncePerRequestFilter {
    private final JwtService jwtService;

    public JwtFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)throws ServletException, IOException {
        String authHeader=request.getHeader("Authorization");
        System.out.println("Auth header: " + authHeader);
        if(authHeader != null && authHeader.toLowerCase().startsWith("bearer ")) {
            String token = authHeader.substring(7);
            System.out.println("jwt token: " + token);
            if (jwtService.validateToken(token)) {
                Long userId = jwtService.extractUserId(token);
                String role = jwtService.extractRole(token);
                List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userId, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(authToken);
                request.setAttribute("userId", userId);
                request.setAttribute("role", role);
                System.out.println("user id " + userId);
                System.out.println("role " + role);
                System.out.println("Token valid: " + jwtService.validateToken(token));
            } else {
                System.out.println("Invalid JWT token");
            }
        }
            else {
                System.out.println("Authorization header missing or does not start with Bearer");
            }
        filterChain.doFilter(request,response);
    }
}
