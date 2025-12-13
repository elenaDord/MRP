package org.example.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.example.exception.AppException;
import org.example.models.entity.Favorite;
import org.example.models.entity.MediaEntry;
import org.example.utils.JsonHelper;
import org.example.service.AuthService;
import org.example.service.FavoriteService;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

public class FavoritesController implements HttpHandler {
    private AuthService authService = new AuthService();
    private FavoriteService favoriteService = new FavoriteService();
    private UUID userId;
    private String path;

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        path = exchange.getRequestURI().getPath();

        try {
            // Check authentication
            String authHeader = exchange.getRequestHeaders().getFirst("Authorization");

            userId = authService.validateToken(authHeader);
            if (userId == null) {
                JsonHelper.sendError(exchange, 401, "Authentication required");
                return;
            }

            if (method.equals("POST") && path.matches(".*/[0-9a-fA-F\\-]{36}$")) {
                addFavorite(exchange);

            } else if (method.equals("GET")) {
                readFavorites(exchange);

            } else if (method.equals("DELETE") && path.matches(".*/[0-9a-fA-F\\-]{36}$")) {
                deleteFavorite(exchange);
            } else {
                JsonHelper.sendError(exchange, 404, "Endpoint not found");
            }
        } catch (AppException e) {
            JsonHelper.sendError(exchange, 400, e.getMessage());
        } catch (IOException e) {
            JsonHelper.sendError(exchange, 400, "Invalid JSON format in request body");
        } catch (SQLException e){
            e.printStackTrace();
            JsonHelper.sendError(exchange, 500, "Internal Server Error"); //Error message anpassen
        }catch (Exception e) {
            e.printStackTrace();
            JsonHelper.sendError(exchange, 500, "Internal server error");
        }

    }

    private void addFavorite (HttpExchange exchange) throws IOException, SQLException {
        Favorite request = new Favorite();
        request.setCreatedByUserId(userId);
        request.setMediaId(extractMediaId(path));
        MediaEntry response = favoriteService.addToFavorites(request);
        JsonHelper.sendResponse(exchange, 200, response);
    }

    private void readFavorites (HttpExchange exchange) throws IOException, SQLException {
        JsonHelper.sendResponse(exchange, 200, favoriteService.readFavorites(userId));
    }

    private void deleteFavorite (HttpExchange exchange) throws IOException, SQLException {
        Favorite request = new Favorite();
        request.setCreatedByUserId(userId);
        request.setFavoriteId(extractMediaId(path));
        MediaEntry response = favoriteService.removeFromFavorites(request);
        JsonHelper.sendResponse(exchange, 200, response);
    }

    private UUID extractMediaId(String path) {
        String[] parts = path.split("/");
        return UUID.fromString(parts[parts.length - 1]);
    }


}

