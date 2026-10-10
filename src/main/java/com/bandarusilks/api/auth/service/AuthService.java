package com.bandarusilks.api.auth.service;

import com.bandarusilks.api.auth.dto.AuthResponse;
import com.bandarusilks.api.auth.dto.LoginRequest;
import com.bandarusilks.api.auth.dto.RegisterRequest;
import com.bandarusilks.api.auth.exception.AuthException;
import com.bandarusilks.api.auth.model.User;
import com.bandarusilks.api.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new AuthException("Username already taken");
        }
        User user = new User(null, request.username(), passwordEncoder.encode(request.password()));
        userRepository.save(user);
        return new AuthResponse(user.getUsername(), "Registered successfully", null);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new AuthException("Invalid username or password"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new AuthException("Invalid username or password");
        }
        String token = jwtService.generateToken(user.getUsername());
        return new AuthResponse(user.getUsername(), "Login successful", token);
    }
}
