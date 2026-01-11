package org.example.dataAccess.RepositoryInterfaces;

import org.example.models.entity.Rating;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public interface RatingRepositoryInterface extends DataBaseInstace{
    public UUID insert(Rating r) throws SQLException;
    public void update(UUID id, int stars, String comment) throws SQLException;
    public void delete(UUID id) throws SQLException;
    public void deleteComment(UUID ratingId) throws SQLException;
    public Rating findById(UUID ratingId) throws SQLException;
    public List<Rating> findByMedia(UUID mediaId) throws SQLException;
    public List<Rating> findByUser(UUID userId) throws SQLException;
    public int countRatingByUser(UUID userId) throws SQLException;
    public boolean isOwner(UUID ratingId, UUID userId) throws SQLException;
    public void setCommentVisible(UUID id, boolean visible) throws SQLException;
    public boolean like(UUID userId, UUID ratingId) throws SQLException;
    public boolean unlike(UUID userId, UUID ratingId) throws SQLException;
    public boolean existsByUserAndMedia(UUID userId, UUID mediaId) throws SQLException;
}
