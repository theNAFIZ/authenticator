package com.naimur.authenticator.controller;

import com.naimur.authenticator.dto.AuthResponse;
import com.naimur.authenticator.dto.LoginRequest;
import com.naimur.authenticator.dto.RegisterRequest;
import com.naimur.authenticator.repository.UserRepository;
import com.naimur.authenticator.security.JwtUtil;
import com.naimur.authenticator.model.User;
import com.naimur.authenticator.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:5173"})
public class AuthController {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtUtil jwtUtil;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<?>> register(@Valid @RequestBody RegisterRequest request) {
        if (userRepository.existsByUsername(request.getEmail())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse<>(false, "Email already exists"));
        }

        User user = new User(
                request.getEmail(),
                passwordEncoder.encode(request.getPassword())
        );
        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getUsername(), user.getId());

        return ResponseEntity.ok(new ApiResponse<>(true, "Registration successful",
                new AuthResponse(token, user.getUsername(), user.getId())));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(@Valid @RequestBody LoginRequest request) {
        User user = userRepository.findByUsername(request.getEmail())
                .orElse(null);

        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse<>(false, "Invalid email or password"));
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getId());

        return ResponseEntity.ok(new ApiResponse<>(true, "Login successful",
                new AuthResponse(token, user.getUsername(), user.getId())));
    }

    @GetMapping("/verify")
    public ResponseEntity<ApiResponse<?>> verifyToken(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String email = jwtUtil.extractUsername(token);
            Long userId = jwtUtil.extractUserId(token);

            if (jwtUtil.validateToken(token, email)) {
                return ResponseEntity.ok(new ApiResponse<>(true, "Token valid",
                        new AuthResponse(token, email, userId)));
            }
        } catch (Exception e) {
            // Invalid token
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiResponse<>(false, "Invalid or expired token"));
    }
}
