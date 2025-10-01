package org.example.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import org.example.exception.InvalidCredentialsException;
import org.example.exception.InvalidInputException;
import org.example.models.dto.request.LoginRequest;
import org.example.models.dto.request.RegistrationRequest;
import org.example.models.dto.response.LoginResponse;
import org.example.models.dto.response.RegistrationResponse;
import org.example.repository.MockUserRepository;

import java.util.UUID;

public class AuthService {

    private MockUserRepository userRepository = new MockUserRepository();

    public RegistrationResponse register(RegistrationRequest request) {
        if (!request.isValid()) {
            throw new InvalidInputException("Invalid username or password. Username must be 3-50 characters, password at least 6 characters");
        }

        if (userRepository.userExists(request.getUsername())) {
            throw new InvalidInputException("User already exists");
        }

        String passwordHash = BCrypt.withDefaults().hashToString(12, request.getPassword().toCharArray());

        // normal: userRepository.save(...)
        String userId = UUID.randomUUID().toString();

        return new RegistrationResponse(userId, request.getUsername(), "User registered successfully");
    }

    public LoginResponse login(LoginRequest request) {
        if (!request.isValid()) {
            throw new InvalidInputException("Username and password are required");
        }

        if (!userRepository.validateCredentials(request.getUsername(), request.getPassword())) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        String token = UUID.randomUUID().toString();
        //Repository.saveToken()

        return new LoginResponse(token, "Login successful", userRepository.getUserId());
    }
}
