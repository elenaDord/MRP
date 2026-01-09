package org.example.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.example.exception.AppException;
import org.example.service.AuthService;
import org.example.service.RecommendationService;
import org.example.utils.JsonHelper;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

public class RecommendationController implements HttpHandler {

    private final AuthService authService = new AuthService();
    private final RecommendationService recommendationService = new RecommendationService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        try {
            UUID userId = authService.validateToken(
                    exchange.getRequestHeaders().getFirst("Authorization")
            );

            if (userId == null) {
                JsonHelper.sendError(exchange, 401, "Authentication required");
                return;
            }

            if (exchange.getRequestMethod().equals("GET")) {
                JsonHelper.sendResponse(
                        exchange,
                        200,
                        recommendationService.getRecommendationsForUser(userId)
                );
            } else {
                JsonHelper.sendError(exchange, 404, "Endpoint not found");
            }

        } catch (AppException e) {
            JsonHelper.sendError(exchange, 400, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            JsonHelper.sendError(exchange, 500, "Internal Server Error");
        }
    }
}
