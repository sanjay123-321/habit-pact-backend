package com.HabitPact.service;

import com.HabitPact.dto.AuthResponse;
import com.HabitPact.dto.LoginRequest;
import com.HabitPact.dto.RegisterRequest;
import com.HabitPact.entity.User;
import com.HabitPact.exception.ApiException;
import com.HabitPact.repository.UserRepository;
import com.HabitPact.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ApiException(HttpStatus.CONFLICT, "That username is taken.");
        }
        if (userRepository.existsByEmailId(request.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "That email is already registered.");
        }
        User user = new User();
        user.setUsername(request.username());
        user.setEmailId(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        return toResponse(userRepository.save(user));
    }

    public AuthResponse login(LoginRequest request) {
        // Same message for both cases, so nobody can find out which usernames exist
        User user = userRepository.findByUsername(request.username())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPassword()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Wrong username or password."));
        return toResponse(user);
    }

    private AuthResponse toResponse(User user) {
        return new AuthResponse(jwtUtil.generateToken(user.getId()), user.getId(), user.getUsername());
    }
}
