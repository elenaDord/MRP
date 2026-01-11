package org.example.service;

import org.example.dataAccess.RatingRepository;
import org.example.dataAccess.RepositoryInterfaces.RatingRepositoryInterface;
import org.example.exception.InvalidInputException;
import org.example.exception.UnauthorizedOperationException;
import org.example.models.entity.Rating;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class RatingService {

    private RatingRepositoryInterface ratingRepository;

    public RatingService() {
        this.ratingRepository = new RatingRepository();
    }

    // Für UnitTests
    public RatingService(RatingRepositoryInterface ratingRepository) {
        this.ratingRepository = ratingRepository;
    }

    public Rating createRating(UUID userId, UUID mediaId, int stars, String comment)
            throws SQLException {

        validateStarValue(stars);

        if (ratingRepository.existsByUserAndMedia(userId, mediaId)) {
            throw new InvalidInputException("User has already rated this media");
        }

        Rating rating = new Rating(null, userId, stars, mediaId, comment);
        UUID id = ratingRepository.insert(rating);
        return ratingRepository.findById(id);
    }


    public Rating updateRating(UUID userId, UUID ratingId, int stars, String comment)
            throws SQLException {

        validateStarValue(stars);
        checkEditable(ratingId, userId);

        ratingRepository.update(ratingId, stars, comment);
        return ratingRepository.findById(ratingId);
    }

    public Rating deleteRating(UUID userId, UUID ratingId) throws SQLException {

        Rating rating = ratingRepository.findById(ratingId);
        if (rating == null) {
            throw new InvalidInputException("Rating not found");
        }

        checkDeletable(ratingId, userId);

        ratingRepository.delete(ratingId);

        return rating;
    }

    public Rating deleteRatingComment(UUID userId, UUID ratingId)
            throws SQLException {

        Rating rating = ratingRepository.findById(ratingId);
        if (rating == null) {
            throw new InvalidInputException("Rating not found");
        }

        checkEditable(ratingId, userId);

        ratingRepository.deleteComment(ratingId);
        return ratingRepository.findById(ratingId);
    }

    public Rating setCommentVisible(UUID userId, UUID ratingId, boolean visible)
            throws SQLException {

        checkEditable(ratingId, userId);
        ratingRepository.setCommentVisible(ratingId, visible);
        return ratingRepository.findById(ratingId);
    }

    public boolean likeRating(UUID userId, UUID ratingId) throws SQLException {
        return ratingRepository.like(userId, ratingId);
    }

    public boolean unlikeRating(UUID userId, UUID ratingId) throws SQLException {
        return ratingRepository.unlike(userId, ratingId);
    }

    public List<Rating> getRatingsByMedia(UUID mediaId) throws SQLException {
        return ratingRepository.findByMedia(mediaId);
    }

    public List<Rating> getRatingsByUser(UUID userId) throws SQLException {
        return ratingRepository.findByUser(userId);
    }

    private void checkEditable(UUID ratingId, UUID userId) throws SQLException {
        if (!ratingRepository.isOwner(ratingId, userId))
            throw new UnauthorizedOperationException("Rating not editable by this user");
    }

    private void checkDeletable(UUID ratingId, UUID userId) throws SQLException {
        checkEditable(ratingId, userId);
    }

    private void validateStarValue(int stars) {
        if (stars < 1 || stars > 5)
            throw new InvalidInputException("Star value must be between 1 and 5");
    }

    public int countRatingByUser(UUID userId) throws SQLException {
        return ratingRepository.countRatingByUser(userId);
    }

}
