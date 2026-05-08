package com.rentalapp.service;


// Add imports
import com.rentalapp.service.CustomUserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.authentication.BadCredentialsException;
import com.rentalapp.dto.request.AuthRequest;
import com.rentalapp.dto.response.AuthResponse;
import com.rentalapp.exception.ResourceNotFoundException;
import com.rentalapp.model.User;
import com.rentalapp.repository.UserRepository;
import com.rentalapp.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service                  // Tells Spring this is a service bean
@RequiredArgsConstructor  // Lombok: generates constructor for all final fields
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    // Add to fields
    private final CustomUserDetailsService userDetailsService;

    public AuthResponse register(AuthRequest.Register request) {

        // Step 1: Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "Email already in use: " + request.getEmail()
            );
        }

        // Step 2: Build the user object
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword())) // Hash it!
                .isVerified(false)
                .build();

        // Step 3: Save to database
        userRepository.save(user);

        // Step 4: Generate JWT token
        String token = jwtUtil.generateToken(user.getEmail());

        // Step 5: Return response (no password!)
        return AuthResponse.builder()
                .token(token)
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .build();
    }

    public AuthResponse login(AuthRequest.Login request) {

        // Manually load user and verify password
        UserDetails userDetails = userDetailsService
                .loadUserByUsername(request.getEmail());

        if (!passwordEncoder.matches(
                request.getPassword(), userDetails.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        // Load full user entity from DB
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        // Generate token
        String token = jwtUtil.generateToken(user.getEmail());

        return AuthResponse.builder()
                .token(token)
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .build();
    }
}