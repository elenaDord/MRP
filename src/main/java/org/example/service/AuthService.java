package org.example.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import org.example.dataAccess.RepositoryInterfaces.UserAuthRepositoryInterface;
import org.example.exception.InvalidCredentialsException;
import org.example.exception.InvalidInputException;
import org.example.models.dto.request.LoginRequest;
import org.example.models.dto.request.RegistrationRequest;
import org.example.models.dto.response.LoginResponse;
import org.example.models.dto.response.RegistrationResponse;
import org.example.utils.UUIDGenerator;
import org.example.dataAccess.UserAuthRepository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class AuthService {

    //private final UserAuthRepository userRepo = new UserAuthRepository();
    private UserAuthRepositoryInterface userRepo;

    public AuthService() {
        this.userRepo = new UserAuthRepository();
    }

    //für UnitTests
    public AuthService(UserAuthRepositoryInterface userRepo) {
        this.userRepo = userRepo;
    }

    public RegistrationResponse register(RegistrationRequest request) throws SQLException {

        //Input Vaidation
        if(request.getUsername() == null || request.getUsername().trim().isEmpty() ||
                request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            throw new InvalidInputException("Username and password are required");
        }

        if (request.getUsername().length() < 3 || request.getUsername().length() > 50 ||
                request.getPassword().length() < 6) {
            throw new InvalidInputException("Username must be 3–50 characters, password at least 6 characters");
        }

        if (userRepo.userExists(request.getUsername())) {
            throw new InvalidInputException("User already exists");
        }

        String passwordHash = BCrypt.withDefaults()
                .hashToString(12, request.getPassword().toCharArray());

        UUID userId = userRepo.saveUser(
                request.getUsername(),
                passwordHash,
                request.getFirstName(),   // ← optional
                request.getLastName()     // ← optional
        );

        return new RegistrationResponse(
                userId,
                request.getUsername(),
                request.getFirstName(),
                request.getLastName(),
                "User registered successfully"
        );
    }


    public LoginResponse login(LoginRequest request) throws SQLException {
        // Input validation
        if(request.getUsername() == null || request.getUsername().trim().isEmpty() ||
                request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            throw new InvalidInputException("Username and password are required");
        }

        ResultSet userData = userRepo.findUserByUsername(request.getUsername());

        //check if user exists
        if (!userData.next()) {
            throw new InvalidCredentialsException("User does not exist");
        }

        UUID userId = UUID.fromString(userData.getString("id"));
        String passwordHash = userData.getString("password_hash");


        // Verify password
        BCrypt.Result result = BCrypt.verifyer().verify(request.getPassword().toCharArray(), passwordHash);
        if (!result.verified) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        // Generate token
        UUID token = UUIDGenerator.generateUUIDv7();

        // Store token
        userRepo.saveAuthToken(token, userId);

        return new LoginResponse(token, "Login successful", userId);
    }

    public UUID validateToken(String authHeader) throws SQLException {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
        return null; }

    String tokenString = authHeader.substring("Bearer ".length()).trim(); UUID token;

        try { token = UUID.fromString(tokenString); }
        catch (IllegalArgumentException e) {
        return null; }

        return userRepo.validateUser(token);
    }

}
