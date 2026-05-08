package com.rentalapp.config;

import com.rentalapp.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // Step 1: Get the Authorization header
        // Every request should have: Authorization: Bearer eyJhbG...
        final String authHeader = request.getHeader("Authorization");

        // Step 2: If no token, skip filter and continue
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Step 3: Extract token (remove "Bearer " prefix)
        final String token = authHeader.substring(7);

        // Step 4: Extract email from token
        final String email = jwtUtil.extractEmail(token);

        // Step 5: If email found and user not already authenticated
        if (email != null &&
                SecurityContextHolder.getContext().getAuthentication() == null) {

            // Step 6: Load user from DB
            UserDetails userDetails =
                    userDetailsService.loadUserByUsername(email);

            // Step 7: Validate token
            if (jwtUtil.isTokenValid(token)) {

                // Step 8: Create authentication object
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                authToken.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request)
                );

                // Step 9: Set authentication in security context
                // Spring now knows who this user is for this request
                SecurityContextHolder.getContext()
                        .setAuthentication(authToken);
            }
        }

        // Step 10: Continue to next filter/controller
        filterChain.doFilter(request, response);
    }
}