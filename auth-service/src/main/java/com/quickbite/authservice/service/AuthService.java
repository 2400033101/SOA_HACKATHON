
package com.quickbite.authservice.service;

import com.quickbite.authservice.dto.AuthRequest;
import com.quickbite.authservice.dto.AuthResponse;
import com.quickbite.authservice.dto.RegisterRequest;
import com.quickbite.authservice.model.User;
import com.quickbite.authservice.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            JwtService jwtService,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse register(RegisterRequest request) {

        String username = request.getUsername();
        String password = request.getPassword();

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Username and password are required");
        }

        username = username.trim();

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "Username already exists");
        }

        String encodedPassword = passwordEncoder.encode(password);

        User user = new User(username, encodedPassword);

        userRepository.save(user);

        return new AuthResponse("Registration successful");
    }

    public AuthResponse login(AuthRequest request) {

        if (request.getUsername() == null
                || request.getPassword() == null) {
            throw new IllegalArgumentException(
                    "Invalid username or password");
        }

        String username = request.getUsername().trim();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid username or password"));

        if (!passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {

            throw new IllegalArgumentException(
                    "Invalid username or password");
        }

        String token = jwtService.generateToken(username);

        return new AuthResponse("Login successful", token);
    }
}
