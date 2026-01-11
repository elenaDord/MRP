package org.example.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.example.models.entity.User;
import org.example.service.AuthService;
import org.example.service.UserService;
import org.example.utils.JsonHelper;
import org.postgresql.util.PSQLException;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

public class UserController implements HttpHandler {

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

            if (exchange.getRequestMethod().equals("GET")) {
                JsonHelper.sendResponse(exchange, 200,
                        userService.getUserProfile(userId)
                );

            } else if (exchange.getRequestMethod().equals("PATCH")) {
                User profile =
                        JsonHelper.parseRequest(exchange, User.class);

                User updated = userService.updateProfile(userId, profile);
                JsonHelper.sendResponse(exchange, 200, updated);

            } else {
                JsonHelper.sendError(exchange, 405, "Method not allowed");
            }
        } catch (PSQLException e) {
            if (e.getMessage().contains("ux_rating_user_media")) {
                JsonHelper.sendError(exchange, 500, "User already exists");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JsonHelper.sendError(exchange, 500, "Internal Server Error");
        }  catch (Exception e) {
            JsonHelper.sendError(exchange, 500, e.getMessage());
        }
    }
}
