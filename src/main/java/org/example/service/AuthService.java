package org.example.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.sun.net.httpserver.HttpExchange;
import org.example.models.dto.request.LoginRequest;
import org.example.models.dto.request.RegistrationRequest;
import org.example.models.dto.response.LoginResponse;
import org.example.models.dto.response.RegistrationResponse;
import org.example.utils.JsonHelper;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

public class AuthService {

    public static void register(HttpExchange exchange) throws IOException, SQLException {
        // DTO aus Request parsen
        RegistrationRequest request = JsonHelper.parseRequest(exchange, RegistrationRequest.class);

        // Validation mit DTO
        if (!request.isValid()) {
            JsonHelper.sendError(exchange, 400, "Invalid username or password. Username must be 3-50 characters, password at least 6 characters");
            return;
        }

        // Business Logic
        String passwordHash = BCrypt.withDefaults().hashToString(12, request.getPassword().toCharArray());
        String userId = "0189e8c6-6b1b-7def-b95b-6f2b8cdffd5a"; // Hier würden Sie normalerweise in DB speichern

        // Response DTO erstellen
        RegistrationResponse response = new RegistrationResponse(
                userId,
                request.getUsername(),
                "User registered successfully"
        );

        JsonHelper.sendResponse(exchange, 201, response);
    }

    public static void login(HttpExchange exchange) throws IOException, SQLException {
        // DTO aus Request parsen
        LoginRequest request = JsonHelper.parseRequest(exchange, LoginRequest.class);

        // Validation
        if (!request.isValid()) {
            JsonHelper.sendError(exchange, 400, "Username and password are required");
            return;
        }

        // Mock Authentication (hier würden Sie gegen DB prüfen)
        String mockUserName = "user123";
        String mockPassword = "password123";

        if (!mockUserName.equals(request.getUsername()) || !mockPassword.equals(request.getPassword())) {
            JsonHelper.sendError(exchange, 401, "Invalid credentials");
            return;
        }

        // Token generieren
        String token = UUID.randomUUID().toString();
        // TODO: Token in DB speichern

        // Response DTO erstellen
        LoginResponse response = new LoginResponse(
                token,
                "Login successful",
                "0189e8c6-6b1b-7def-b95b-6f2b8cdffd5a"
        );

        JsonHelper.sendResponse(exchange, 200, response);
    }
}