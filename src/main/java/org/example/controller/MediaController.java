package org.example.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.example.exception.InvalidInputException;
import org.example.exception.UnauthorizedOperationException;
import org.example.models.dto.request.MediaRequest;
import org.example.models.entity.MediaEntry;
import org.example.service.AuthService;
import org.example.service.MediaService;
import org.example.utils.JsonHelper;
import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

public class MediaController implements HttpHandler {

    private MediaService mediaService = new MediaService();
    private AuthService authService = new AuthService();
    private UUID userId;
    private String path;

    @Override
    public void handle(HttpExchange exchange) throws IOException { //TODO: Exception behandeln
        String method = exchange.getRequestMethod();
        path = exchange.getRequestURI().getPath();

        try {
            // Check authentication
            String authHeader = exchange.getRequestHeaders().getFirst("Authorization");
            System.out.println("HEADER: " + authHeader);

            userId = authService.validateToken(authHeader);
            if (userId == null) {
                JsonHelper.sendError(exchange, 401, "Authentication required");
                return;
            }

            if (path.endsWith("/create") && method.equals("POST")) {
                createMedia(exchange);
            } else if (path.endsWith("/update") && method.equals("PUT")) {
                updateMedia(exchange);
            } else if (path.endsWith("/read") && method.equals("GET")) {
                readMedia(exchange);
            } else if (path.endsWith("/delete") && method.equals("DELETE")) {
                deleteMedia(exchange);
            } else {
                JsonHelper.sendError(exchange, 404, "Endpoint not found");
            }
        } catch (InvalidInputException e) {
            JsonHelper.sendError(exchange, 400, e.getMessage());
        }/*catch (InvalidCredentialsException e) { //TODO: soll von authenticateUser geworfen werden
            JsonHelper.sendError(exchange, 401, e.getMessage());
        }*/ catch (IOException e) {
            JsonHelper.sendError(exchange, 400, "Invalid JSON format in request body");
        } catch (UnauthorizedOperationException e) {
            JsonHelper.sendError(exchange, 403, e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            JsonHelper.sendError(exchange, 500, "Internal server error");
        }
    }
    private void createMedia(HttpExchange exchange) throws IOException, SQLException {
        MediaRequest request = JsonHelper.parseRequest(exchange, MediaRequest.class); //hier den Konstruktor von MediaEntry, statt DTO?
        UUID mediaId = mediaService.createNewMediaEntry(request, userId);
        JsonHelper.sendResponse(exchange, 200, "MediaId: " + mediaId.toString());
    }

    private void readMedia (HttpExchange exchange) throws IOException, SQLException {
        JsonHelper.sendResponse(exchange, 200, mediaService.readMediaEntry(userId));
    }

    private void updateMedia(HttpExchange exchange) throws IOException, SQLException {
        MediaRequest request = JsonHelper.parseRequest(exchange, MediaRequest.class);
        MediaEntry response = mediaService.updateMediaEntry(request, userId);
        JsonHelper.sendResponse(exchange, 200, response);
    }

    private void deleteMedia(HttpExchange exchange) throws IOException, SQLException {
        UUID mediaId = extractMediaId(path);
        MediaEntry response = mediaService.deleteMediaEntry(mediaId, userId);
        JsonHelper.sendResponse(exchange, 200, response);
    }

    private UUID extractMediaId(String path) {
        String[] parts = path.split("/");
        if (parts.length > 3) {
            return UUID.fromString(parts[3]);  // <-- hier die Konvertierung
        }
        throw new IllegalArgumentException("Ungültige Media-ID im Pfad: " + path);
    }
}
