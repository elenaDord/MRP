package org.example.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import org.example.exception.AppException;
import org.example.models.entity.Rating;
import org.example.service.AuthService;
import org.example.service.RatingService;
import org.example.utils.JsonHelper;
import org.postgresql.util.PSQLException;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

public class RatingController implements HttpHandler {

    private final AuthService authService = new AuthService();
    private final RatingService ratingService = new RatingService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {
            UUID userId = authService.validateToken(
                    exchange.getRequestHeaders().getFirst("Authorization")
            );

            if (userId == null) {
                JsonHelper.sendError(exchange, 401, "Authentication required");
                return;
            }

            // POST /ratings/{mediaId}
            if (method.equals("POST") && path.matches(".*/[0-9a-fA-F\\-]{36}$")) {
                createRating(exchange, userId, extractId(path));

                // PUT /ratings/{ratingId}
            } else if (method.equals("PUT") && path.matches(".*/[0-9a-fA-F\\-]{36}$")) {
                updateRating(exchange, userId, extractId(path));

                // DELETE /ratings/{ratingId}
            } else if (method.equals("DELETE") && path.matches(".*/[0-9a-fA-F\\-]{36}$")) {
                deleteRating(exchange, userId, extractId(path));

                // PATCH /ratings/{ratingId}/visible
            } else if (method.equals("PATCH") && path.endsWith("/visible")) {
                setCommentVisible(exchange, userId, extractId(path));

                // POST /ratings/{ratingId}/like
            } else if (method.equals("POST") && path.endsWith("/like")) {
                JsonHelper.sendResponse(exchange, 200,
                        ratingService.likeRating(userId, extractId(path)));

                // DELETE /ratings/{ratingId}/like
            } else if (method.equals("DELETE") && path.endsWith("/like")) {
                JsonHelper.sendResponse(exchange, 200,
                        ratingService.unlikeRating(userId, extractId(path)));

                // DELETE /ratings/{ratingId}/comment
            } else if (method.equals("DELETE") && path.endsWith("/comment")) {
                    deleteRatingComment(exchange, userId, extractId(path));

                // GET /ratings/media/{mediaId}
            } else if (method.equals("GET") && path.contains("/media/")) {
                JsonHelper.sendResponse(exchange, 200,
                        ratingService.getRatingsByMedia(extractId(path)));

                // GET /ratings/user
            } else if (method.equals("GET") && path.contains("/user")) {
                JsonHelper.sendResponse(exchange, 200,
                        ratingService.getRatingsByUser(userId));

            } else {
                JsonHelper.sendError(exchange, 404, "Endpoint not found");
            }

        } catch (AppException e) {
            JsonHelper.sendError(exchange, 400, e.getMessage());
        } catch (PSQLException e) {
            if (e.getMessage().contains("ux_rating_user_media")) {
                JsonHelper.sendError(exchange, 400, "You have already rated this media!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JsonHelper.sendError(exchange, 500, "Internal Server Error");
        }
    }

    private void createRating(HttpExchange ex, UUID userId, UUID mediaId)
            throws IOException, SQLException {

        Rating req = JsonHelper.parseRequest(ex, Rating.class);
        Rating rating = ratingService.createRating(
                userId, mediaId, req.getStarValue(), req.getComment()
        );
        JsonHelper.sendResponse(ex, 201, rating);
    }

    private void updateRating(HttpExchange ex, UUID userId, UUID ratingId)
            throws IOException, SQLException {

        Rating req = JsonHelper.parseRequest(ex, Rating.class);
        JsonHelper.sendResponse(ex, 200,
                ratingService.updateRating(userId, ratingId,
                        req.getStarValue(), req.getComment()));
    }

    private void deleteRating(HttpExchange ex, UUID userId, UUID ratingId)
            throws SQLException, IOException {

        Rating deleted = ratingService.deleteRating(userId, ratingId);
        JsonHelper.sendResponse(ex, 200, deleted);
    }

    private void deleteRatingComment(HttpExchange ex, UUID userId, UUID ratingId)
            throws SQLException, IOException {

        Rating updated = ratingService.deleteRatingComment(userId, ratingId);
        JsonHelper.sendResponse(ex, 200, updated);
    }

    private void setCommentVisible(HttpExchange ex, UUID userId, UUID ratingId)
            throws SQLException, IOException {

        Rating req = JsonHelper.parseRequest(ex, Rating.class);
        JsonHelper.sendResponse(ex, 200,
                ratingService.setCommentVisible(userId, ratingId, req.isCommentVisible()));
    }

    private UUID extractId(String path) {
        String[] parts = path.split("/");

        for (int i = parts.length - 1; i >= 0; i--) {
            if (parts[i].matches("[0-9a-fA-F\\-]{36}")) {
                return UUID.fromString(parts[i]);
            }
        }

        throw new IllegalArgumentException("No UUID found in path: " + path);
    }
}

