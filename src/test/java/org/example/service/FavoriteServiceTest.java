package org.example.service;

import org.example.dataAccess.RepositoryInterfaces.FavoriteRepositoryInterface;
import org.example.exception.InvalidInputException;
import org.example.exception.UnauthorizedOperationException;
import org.example.models.entity.Favorite;
import org.example.models.entity.MediaEntry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FavoriteServiceTest {

    private FavoriteRepositoryInterface favoriteRepository;
    private FavoriteService favoriteService;

    @BeforeEach
    void setUp() {
        favoriteRepository = mock(FavoriteRepositoryInterface.class);
        favoriteService = new FavoriteService(favoriteRepository);
    }

    /* ---------------- addToFavorites ---------------- */

    @Test
    void addToFavorites_success() throws SQLException {
        UUID userId = UUID.randomUUID();
        UUID mediaId = UUID.randomUUID();

        Favorite request = new Favorite();
        request.setCreatedBy(userId);
        request.setMediaId(mediaId);

        MediaEntry media = new MediaEntry();
        media.setMediaId(mediaId);

        when(favoriteRepository.existsByUserAndMedia(userId, mediaId))
                .thenReturn(false);
        when(favoriteRepository.findMediaByMediaId(mediaId))
                .thenReturn(media);

        MediaEntry result = favoriteService.addToFavorites(request);

        assertEquals(mediaId, result.getMediaId());
        verify(favoriteRepository).insert(request);
        verify(favoriteRepository).findMediaByMediaId(mediaId);
    }

    @Test
    void addToFavorites_alreadyExists_doesNotInsertAgain() throws SQLException {
        UUID userId = UUID.randomUUID();
        UUID mediaId = UUID.randomUUID();

        Favorite request = new Favorite();
        request.setCreatedBy(userId);
        request.setMediaId(mediaId);

        MediaEntry media = new MediaEntry();
        media.setMediaId(mediaId);

        when(favoriteRepository.existsByUserAndMedia(userId, mediaId))
                .thenReturn(true);
        when(favoriteRepository.findMediaByMediaId(mediaId))
                .thenReturn(media);

        MediaEntry result = favoriteService.addToFavorites(request);

        assertEquals(media, result);
        verify(favoriteRepository, never()).insert(any());
    }

    @Test
    void addToFavorites_nullRequest_throwsException() {
        assertThrows(
                InvalidInputException.class,
                () -> favoriteService.addToFavorites(null)
        );

        verifyNoInteractions(favoriteRepository);
    }

    @Test
    void addToFavorites_missingMediaId_throwsException() {
        Favorite request = new Favorite();

        assertThrows(
                InvalidInputException.class,
                () -> favoriteService.addToFavorites(request)
        );

        verifyNoInteractions(favoriteRepository);
    }

    /* ---------------- removeFromFavorites ---------------- */

    @Test
    void removeFromFavorites_success() throws SQLException {
        UUID userId = UUID.randomUUID();
        UUID mediaId = UUID.randomUUID();

        Favorite request = new Favorite();
        request.setCreatedBy(userId);
        request.setMediaId(mediaId);

        MediaEntry media = new MediaEntry();

        when(favoriteRepository.existsByUserAndMedia(userId, mediaId))
                .thenReturn(true);
        when(favoriteRepository.findMediaByMediaId(mediaId))
                .thenReturn(media);

        MediaEntry result = favoriteService.removeFromFavorites(request);

        assertEquals(media, result);
        verify(favoriteRepository).deleteByUserAndMedia(userId, mediaId);
    }

    @Test
    void removeFromFavorites_nullRequest_throwsException() {
        assertThrows(
                InvalidInputException.class,
                () -> favoriteService.removeFromFavorites(null)
        );

        verifyNoInteractions(favoriteRepository);
    }

    @Test
    void removeFromFavorites_missingUser_throwsUnauthorized() {
        Favorite request = new Favorite();
        request.setMediaId(UUID.randomUUID());

        assertThrows(
                UnauthorizedOperationException.class,
                () -> favoriteService.removeFromFavorites(request)
        );

        verifyNoInteractions(favoriteRepository);
    }

    @Test
    void removeFromFavorites_missingMediaId_throwsException() {
        Favorite request = new Favorite();
        request.setCreatedBy(UUID.randomUUID());

        assertThrows(
                InvalidInputException.class,
                () -> favoriteService.removeFromFavorites(request)
        );

        verifyNoInteractions(favoriteRepository);
    }

    @Test
    void removeFromFavorites_notFavorited_throwsException() throws SQLException {
        UUID userId = UUID.randomUUID();
        UUID mediaId = UUID.randomUUID();

        Favorite request = new Favorite();
        request.setCreatedBy(userId);
        request.setMediaId(mediaId);

        when(favoriteRepository.existsByUserAndMedia(userId, mediaId))
                .thenReturn(false);

        assertThrows(
                InvalidInputException.class,
                () -> favoriteService.removeFromFavorites(request)
        );

        verify(favoriteRepository, never()).deleteByUserAndMedia(any(), any());
    }

    @Test
    void removeFromFavorites_mediaNotFound_throwsException() throws SQLException {
        UUID userId = UUID.randomUUID();
        UUID mediaId = UUID.randomUUID();

        Favorite request = new Favorite();
        request.setCreatedBy(userId);
        request.setMediaId(mediaId);

        when(favoriteRepository.existsByUserAndMedia(userId, mediaId))
                .thenReturn(true);
        when(favoriteRepository.findMediaByMediaId(mediaId))
                .thenReturn(null);

        assertThrows(
                InvalidInputException.class,
                () -> favoriteService.removeFromFavorites(request)
        );

        verify(favoriteRepository, never()).deleteByUserAndMedia(any(), any());
    }

    /* ---------------- readFavorites ---------------- */

    @Test
    void readFavorites_emptyList() throws SQLException {
        UUID userId = UUID.randomUUID();

        when(favoriteRepository.findFavoritesByUser(userId))
                .thenReturn(List.of());

        List<MediaEntry> result = favoriteService.readFavorites(userId);

        assertTrue(result.isEmpty());
        verify(favoriteRepository).findFavoritesByUser(userId);
    }

    @Test
    void readFavorites_multipleEntries() throws SQLException {
        UUID userId = UUID.randomUUID();

        MediaEntry media1 = new MediaEntry();
        MediaEntry media2 = new MediaEntry();

        when(favoriteRepository.findFavoritesByUser(userId))
                .thenReturn(List.of(media1, media2));

        List<MediaEntry> result = favoriteService.readFavorites(userId);

        assertEquals(2, result.size());
        assertTrue(result.contains(media1));
        assertTrue(result.contains(media2));
    }
}
