
package com.smartfix.security;

import java.io.IOException;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.smartfix.entity.User;
import com.smartfix.repository.UserRepository;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Set<String> SUPPORTED_ROLES =
            Set.of("STUDENT", "STAFF", "ADMIN", "TEACHER");

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserRepository userRepository) {

        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        // Check whether the Authorization header contains a Bearer token
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {
            Integer userId = jwtService.extractUserId(token);
            User user;
            if (userId != null) {
                user = userRepository.findById(userId)
                        .orElseThrow(() -> new RuntimeException("User not found"));
            } else {
                String email = jwtService.extractEmail(token);
                user = userRepository.findByEmail(email)
                        .orElseThrow(() -> new RuntimeException("User not found"));
            }

            if (!Boolean.TRUE.equals(user.getActive())) {
                SecurityContextHolder.clearContext();
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write(
                        "{\"error\":\"User account is inactive or does not exist\"}"
                );
                return;
            }
            if (user.getPasswordChangedAt() != null) {
                java.util.Date issuedAt = jwtService.extractIssuedAt(token);
                java.time.Instant changedAt = user.getPasswordChangedAt()
                        .atZone(java.time.ZoneId.systemDefault())
                        .toInstant();
                if (issuedAt != null && issuedAt.toInstant().isBefore(changedAt.minusSeconds(1))) {
                    SecurityContextHolder.clearContext();
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json");
                    response.getWriter().write(
                            "{\"error\":\"Token has been revoked because the password changed\"}"
                    );
                    return;
                }
            }
            if (SecurityContextHolder.getContext().getAuthentication() == null) {

                String role = normalizeRole(user.getRole());

                if (role == null || !SUPPORTED_ROLES.contains(role)) {
                    SecurityContextHolder.clearContext();
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json");
                    response.getWriter().write(
                            "{\"error\":\"User role is invalid or unsupported\"}"
                    );
                    return;
                }

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                user.getEmail(),
                                null,
                                Collections.singletonList(
                                        new SimpleGrantedAuthority(
                                                "ROLE_" + role
                                        )
                                )
                        );

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }

        } catch (Exception e) {
            SecurityContextHolder.clearContext();
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Invalid or expired JWT token\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String normalizeRole(String role) {
        if (role == null) {
            return null;
        }

        String normalizedRole = role.trim().toUpperCase(Locale.ROOT);
        return normalizedRole.isBlank() ? null : normalizedRole;
    }
}
