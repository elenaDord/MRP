package org.example.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.example.exception.AppException;
import org.example.exception.InvalidInputException;
import org.example.exception.InvalidCredentialsException;
import org.example.models.dto.request.LoginRequest;
import org.example.models.dto.request.RegistrationRequest;
import org.example.models.dto.response.LoginResponse;
import org.example.models.dto.response.RegistrationResponse;
import org.example.service.AuthService;
import org.example.utils.JsonHelper;

import java.io.IOException;
import java.sql.SQLException;

public class AuthController implements HttpHandler {

    private AuthService authService = new AuthService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {
            if (path.endsWith("/register") && method.equals("POST")) {
                handleRegister(exchange);
            } else if (path.endsWith("/login") && method.equals("POST")) {
                handleLogin(exchange);
            } else {
                JsonHelper.sendError(exchange, 404, "Endpoint not found");
            }
        } catch (AppException e) {
            JsonHelper.sendError(exchange, 400, e.getMessage());
        } catch (SQLException e){
            JsonHelper.sendError(exchange, 500, e.getMessage());
        } catch (IOException e) {
            JsonHelper.sendError(exchange, 400, "Invalid JSON format in request body");
        }catch (Exception e) {
            e.printStackTrace();
            JsonHelper.sendError(exchange, 500, "Internal server error");
        }
    }

    private void handleRegister(HttpExchange exchange) throws IOException, SQLException  {
        RegistrationRequest request = JsonHelper.parseRequest(exchange, RegistrationRequest.class);
        RegistrationResponse response = authService.register(request);
        JsonHelper.sendResponse(exchange, 201, response);
    }

    private void handleLogin(HttpExchange exchange) throws IOException, SQLException {
        LoginRequest request = JsonHelper.parseRequest(exchange, LoginRequest.class);
        LoginResponse response = authService.login(request);
        JsonHelper.sendResponse(exchange, 200, response);
    }
}


