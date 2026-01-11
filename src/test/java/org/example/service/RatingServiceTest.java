package org.example.service;

import org.example.dataAccess.RepositoryInterfaces.RatingRepositoryInterface;
import org.example.exception.InvalidInputException;
import org.example.exception.UnauthorizedOperationException;
import org.example.models.entity.Rating;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RatingServiceTest {

    private RatingRepositoryInterface ratingRepository;
    private RatingService ratingService;

    @BeforeEach
    void setUp() {
        ratingRepository = mock(RatingRepositoryInterface.class);
        ratingService = new RatingService(ratingRepository);
    }

    /* ---------------- createRating ---------------- */

    @Test
    void createRating_success() throws SQLException {
        UUID userId = UUID.randomUUID();
        UUID mediaId = UUID.randomUUID();
        UUID ratingId = UUID.randomUUID();

        Rating saved = new Rating(ratingId, userId, 5, mediaId, "Great");

        when(ratingRepository.insert(any())).thenReturn(ratingId);
        when(ratingRepository.findById(ratingId)).thenReturn(saved);

        Rating result = ratingService.createRating(userId, mediaId, 5, "Great");

        assertEquals(5, result.getStarValue());
        assertEquals(userId, result.getCreatedBy());
    }

    @Test
    void createRating_invalidStarsLow_throwsException() {
        assertThrows(
                InvalidInputException.class,
                () -> ratingService.createRating(UUID.randomUUID(), UUID.randomUUID(), 0, "")
        );

        verifyNoInteractions(ratingRepository);
    }

    @Test
    void createRating_invalidStarsHigh_throwsException() {
        assertThrows(
                InvalidInputException.class,
                () -> ratingService.createRating(UUID.randomUUID(), UUID.randomUUID(), 6, "")
        );
    }

    @Test
    void createRating_alreadyExists_throwsException() throws SQLException {
        UUID userId = UUID.randomUUID();
        UUID mediaId = UUID.randomUUID();

        when(ratingRepository.existsByUserAndMedia(userId, mediaId))
                .thenReturn(true);

        assertThrows(
                InvalidInputException.class,
                () -> ratingService.createRating(userId, mediaId, 5, "Nice")
        );

        verify(ratingRepository, never()).insert(any());
    }


    /* ---------------- updateRating ---------------- */

    @Test
    void updateRating_success() throws SQLException {
        UUID userId = UUID.randomUUID();
        UUID ratingId = UUID.randomUUID();

        Rating updated = new Rating(ratingId, userId, 4, UUID.randomUUID(), "Updated");

        when(ratingRepository.isOwner(ratingId, userId)).thenReturn(true);
        when(ratingRepository.findById(ratingId)).thenReturn(updated);

        Rating result = ratingService.updateRating(userId, ratingId, 4, "Updated");

        assertEquals(4, result.getStarValue());
        verify(ratingRepository).update(ratingId, 4, "Updated");
    }

    @Test
    void updateRating_notOwner_throwsUnauthorized() throws SQLException {
        UUID userId = UUID.randomUUID();
        UUID ratingId = UUID.randomUUID();

        when(ratingRepository.isOwner(ratingId, userId)).thenReturn(false);

        assertThrows(
                UnauthorizedOperationException.class,
                () -> ratingService.updateRating(userId, ratingId, 4, "X")
        );
    }

    @Test
    void updateRating_invalidStars_throwsException() {
        assertThrows(
                InvalidInputException.class,
                () -> ratingService.updateRating(UUID.randomUUID(), UUID.randomUUID(), -1, "")
        );
    }

    /* ---------------- deleteRating ---------------- */

    @Test
    void deleteRating_success() throws SQLException {
        UUID userId = UUID.randomUUID();
        UUID ratingId = UUID.randomUUID();

        Rating rating = new Rating(ratingId, userId, 5, UUID.randomUUID(), "Nice");

        when(ratingRepository.findById(ratingId)).thenReturn(rating);
        when(ratingRepository.isOwner(ratingId, userId)).thenReturn(true);

        Rating result = ratingService.deleteRating(userId, ratingId);

        assertEquals(rating, result);
        verify(ratingRepository).delete(ratingId);
    }


    @Test
    void deleteRating_notFound_throwsException() throws SQLException {
        UUID ratingId = UUID.randomUUID();

        when(ratingRepository.findById(ratingId)).thenReturn(null);

        assertThrows(
                InvalidInputException.class,
                () -> ratingService.deleteRating(UUID.randomUUID(), ratingId)
        );
    }

    @Test
    void deleteRating_notOwner_throwsUnauthorized() throws SQLException {
        UUID ratingId = UUID.randomUUID();

        Rating rating = new Rating(ratingId, UUID.randomUUID(), 5, UUID.randomUUID(), "");

        when(ratingRepository.findById(ratingId)).thenReturn(rating);

        assertThrows(
                UnauthorizedOperationException.class,
                () -> ratingService.deleteRating(UUID.randomUUID(), ratingId)
        );
    }

    /* ---------------- setCommentVisible ---------------- */

    @Test
    void setCommentVisible_success() throws SQLException {
        UUID userId = UUID.randomUUID();
        UUID ratingId = UUID.randomUUID();

        Rating rating = new Rating(ratingId, userId, 5, UUID.randomUUID(), "");

        when(ratingRepository.isOwner(ratingId, userId)).thenReturn(true);
        when(ratingRepository.findById(ratingId)).thenReturn(rating);

        Rating result = ratingService.setCommentVisible(userId, ratingId, true);

        assertEquals(rating, result);
        verify(ratingRepository).setCommentVisible(ratingId, true);
    }

    @Test
    void setCommentVisible_notOwner_throwsUnauthorized() throws SQLException {
        UUID userId = UUID.randomUUID();
        UUID ratingId = UUID.randomUUID();

        when(ratingRepository.isOwner(ratingId, userId)).thenReturn(false);

        assertThrows(
                UnauthorizedOperationException.class,
                () -> ratingService.setCommentVisible(userId, ratingId, true)
        );
    }

    @Test
    void getRatingsByMedia_success() throws SQLException {
        UUID mediaId = UUID.randomUUID();

        when(ratingRepository.findByMedia(mediaId)).thenReturn(List.of());

        assertNotNull(ratingService.getRatingsByMedia(mediaId));
    }

    @Test
    void getRatingsByUser_success() throws SQLException {
        UUID userId = UUID.randomUUID();

        when(ratingRepository.findByUser(userId)).thenReturn(List.of());

        assertNotNull(ratingService.getRatingsByUser(userId));
    }

    /*------------------delete ratingComment---------*/

    @Test
    void deleteRatingComment_notOwner_throwsUnauthorized() throws SQLException {
        UUID userId = UUID.randomUUID();
        UUID ratingId = UUID.randomUUID();

        Rating rating = new Rating(ratingId, UUID.randomUUID(), 5, UUID.randomUUID(), "Text");

        when(ratingRepository.findById(ratingId)).thenReturn(rating);
        when(ratingRepository.isOwner(ratingId, userId)).thenReturn(false);

        assertThrows(
                UnauthorizedOperationException.class,
                () -> ratingService.deleteRatingComment(userId, ratingId)
        );
    }


}
