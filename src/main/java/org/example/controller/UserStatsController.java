package org.example.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.example.service.AuthService;
import org.example.service.UserService;
import org.example.utils.JsonHelper;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

public class UserStatsController implements HttpHandler {

    private final AuthService authService = new AuthService();
    private final UserService userService = new UserService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        try {
            UUID userId = authService.validateToken(
                    exchange.getRequestHeaders().getFirst("Authorization")
            );

            if (userId == null) {
                JsonHelper.sendError(exchange, 401, "Unauthorized");
                return;
            }

            if (!exchange.getRequestMethod().equals("GET")) {
                JsonHelper.sendError(exchange, 405, "Method not allowed");
                return;
            }

            JsonHelper.sendResponse(exchange, 200,
                    userService.getUserStats(userId)
            );

        } catch (SQLException e) {
            e.printStackTrace();
            JsonHelper.sendError(exchange, 500, "Internal Server Error");
        }
    }
}
