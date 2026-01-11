package org.example.dataAccess;

import org.example.dataAccess.RepositoryInterfaces.RatingRepositoryInterface;
import org.example.models.entity.Rating;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RatingRepository implements RatingRepositoryInterface {

    public UUID insert(Rating r) throws SQLException {
        String sql = """
            INSERT INTO rating (created_by, media_id, star_value, comment)
            VALUES (?, ?, ?, ?)
            RETURNING id
        """;

        return db.insertReturningId(sql,
                r.getCreatedBy(),
                r.getMediaId(),
                r.getStarValue(),
                r.getComment()
        );
    }

    public void update(UUID id, int stars, String comment) throws SQLException {
        String sql = """
            UPDATE rating
            SET star_value = ?, comment = ?, comment_visible = false
            WHERE id = ?
        """;
        db.update(sql, stars, comment, id);
    }

    public void delete(UUID id) throws SQLException {
        db.update("DELETE FROM rating WHERE id = ?", id);
    }

    public void deleteComment(UUID ratingId) throws SQLException {
        String sql = """
        UPDATE rating
        SET comment = NULL,
            comment_visible = false
        WHERE id = ?
    """;
        db.update(sql, ratingId);
    }

    public Rating findById(UUID ratingId) throws SQLException {
            String sql = """
            SELECT r.*,
                   COUNT(rl.user_id) AS like_count
            FROM rating r
            LEFT JOIN rating_like rl ON r.id = rl.rating_id
            WHERE r.id = ?
            GROUP BY r.id
        """;

        try (ResultSet rs = db.query(sql, ratingId)) {
            if (rs.next()) {
                return map(rs);
            }
            return null;
        }
    }

    public List<Rating> findByMedia(UUID mediaId) throws SQLException {

        String sql = """
        SELECT
            r.id,
            r.created_by,
            r.media_id,
            r.star_value,
            CASE
                WHEN r.comment_visible = true THEN r.comment
                ELSE NULL
            END AS comment,
            r.comment_visible,
            r.created_at,
            COUNT(rl.user_id) AS like_count
        FROM rating r
        LEFT JOIN rating_like rl ON r.id = rl.rating_id
        WHERE r.media_id = ?
        GROUP BY r.id
        ORDER BY r.created_at DESC
    """;

        return findMany(sql, mediaId);
    }


    public List<Rating> findByUser(UUID userId) throws SQLException {
            String sql = """
            SELECT r.*,
                   COUNT(rl.user_id) AS like_count
            FROM rating r
            LEFT JOIN rating_like rl ON r.id = rl.rating_id
            WHERE r.created_by = ?
            GROUP BY r.id
            ORDER BY r.created_at DESC
        """;

        return findMany(sql, userId);
    }

    public int countRatingByUser(UUID userId) throws SQLException {

        String sql = """
        SELECT COUNT(*)
        FROM rating
        WHERE created_by = ?
    """;

        try (ResultSet rs = db.query(sql, userId)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }

    public boolean isOwner(UUID ratingId, UUID userId) throws SQLException {
        String sql = "SELECT 1 FROM rating WHERE id = ? AND created_by = ?";
        try (ResultSet rs = db.query(sql, ratingId, userId)) {
            return rs.next();
        }
    }

    public void setCommentVisible(UUID id, boolean visible) throws SQLException {
        db.update("UPDATE rating SET comment_visible = ? WHERE id = ?", visible, id);
    }

    public boolean like(UUID userId, UUID ratingId) throws SQLException {
        String sql = """
            INSERT INTO rating_like (rating_id, user_id)
            VALUES (?, ?) ON CONFLICT DO NOTHING
        """;
        return db.update(sql, ratingId, userId) > 0;
    }

    public boolean unlike(UUID userId, UUID ratingId) throws SQLException {
        return db.update(
                "DELETE FROM rating_like WHERE rating_id = ? AND user_id = ?",
                ratingId, userId) > 0;
    }

    public boolean existsByUserAndMedia(UUID userId, UUID mediaId) throws SQLException {
        String sql = "SELECT 1 FROM rating WHERE created_by = ? AND media_id = ?";
        try (ResultSet rs = db.query(sql, userId, mediaId)) {
            return rs.next();
        }
    }

    private List<Rating> findMany(String sql, UUID id) throws SQLException {
        List<Rating> list = new ArrayList<>();
        try (ResultSet rs = db.query(sql, id)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    private Rating map(ResultSet rs) throws SQLException {

        Rating rating = new Rating();

        rating.setRatingId((UUID) rs.getObject("id"));
        rating.setCreatedBy((UUID) rs.getObject("created_by"));
        rating.setMediaId((UUID) rs.getObject("media_id"));

        rating.setStarValue(rs.getInt("star_value"));
        rating.setComment(rs.getString("comment"));
        rating.setCommentVisible(rs.getBoolean("comment_visible"));

        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            rating.setCreatedAt(ts.toLocalDateTime());
        }

        rating.setLikeCount(rs.getInt("like_count"));

        return rating;
    }


}

