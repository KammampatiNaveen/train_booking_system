package com.example.train_booking_system.util;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String token = request.getHeader("Authorization");

        if (token != null && token.startsWith("Bearer ")) {
            try {
                // FIXED: Now extracts userId from email lookup or claims
                String email = jwtUtil.extractUsername(token.substring(7));
                if (email != null) {
                    // Store userId OR email - controllers can use either
                    request.setAttribute("userEmail", email);
                    // If you want userId, add it to JWT claims during generation
                    request.setAttribute("userId", jwtUtil.getUserIdFromEmail(email));
                }
            } catch (Exception e) {
                // Invalid token - continue without auth
            }
        }

        filterChain.doFilter(request, response);
    }
}
