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
        UUID favoriteId = UUID.randomUUID();
        UUID mediaId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Favorite request = new Favorite();
        request.setMediaId(mediaId);
        request.setCreatedBy(userId);

        MediaEntry media = new MediaEntry();
        media.setMediaId(mediaId);
        media.setCreatedBy(userId);

        when(favoriteRepository.insert(request)).thenReturn(favoriteId);
        when(favoriteRepository.findMediaByFavoriteId(favoriteId)).thenReturn(media);

        MediaEntry result = favoriteService.addToFavorites(request);

        assertEquals(mediaId, result.getMediaId());
        verify(favoriteRepository).insert(request);
        verify(favoriteRepository).findMediaByFavoriteId(favoriteId);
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

    // ---------------- removeFromFavorites ----------------

    @Test
    void removeFromFavorites_success() throws SQLException {
        UUID favoriteId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Favorite request = new Favorite();
        request.setFavoriteId(favoriteId);
        request.setCreatedBy(userId);

        MediaEntry media = new MediaEntry();
        media.setCreatedBy(userId);

        when(favoriteRepository.findMediaByFavoriteId(favoriteId)).thenReturn(media);

        MediaEntry result = favoriteService.removeFromFavorites(request);

        assertEquals(media, result);
        verify(favoriteRepository).deleteById(favoriteId);
    }

    @Test
    void removeFromFavorites_missingFavoriteId_throwsException() {
        Favorite request = new Favorite();

        assertThrows(
                InvalidInputException.class,
                () -> favoriteService.removeFromFavorites(request)
        );

        verifyNoInteractions(favoriteRepository);
    }

    @Test
    void removeFromFavorites_mediaNotFound_throwsException() throws SQLException {
        UUID favoriteId = UUID.randomUUID();

        Favorite request = new Favorite();
        request.setFavoriteId(favoriteId);

        when(favoriteRepository.findMediaByFavoriteId(favoriteId)).thenReturn(null);

        assertThrows(
                InvalidInputException.class,
                () -> favoriteService.removeFromFavorites(request)
        );

        verify(favoriteRepository).findMediaByFavoriteId(favoriteId);
        verify(favoriteRepository, never()).deleteById(any());
    }

    @Test
    void removeFromFavorites_notOwner_throwsUnauthorized() throws SQLException {
        UUID favoriteId = UUID.randomUUID();

        Favorite request = new Favorite();
        request.setFavoriteId(favoriteId);
        request.setCreatedBy(UUID.randomUUID());

        MediaEntry media = new MediaEntry();
        media.setCreatedBy(UUID.randomUUID());

        when(favoriteRepository.findMediaByFavoriteId(favoriteId)).thenReturn(media);

        assertThrows(
                UnauthorizedOperationException.class,
                () -> favoriteService.removeFromFavorites(request)
        );

        verify(favoriteRepository, never()).deleteById(any());
    }

    /* ---------------- readFavorites ---------------- */

    @Test
    void readFavorites_emptyList() throws SQLException {
        UUID userId = UUID.randomUUID();

        when(favoriteRepository.findAllByUser(userId)).thenReturn(List.of());

        List<MediaEntry> result = favoriteService.readFavorites(userId);

        assertTrue(result.isEmpty());
        verify(favoriteRepository).findAllByUser(userId);
    }

    @Test
    void readFavorites_multipleEntries() throws SQLException {
        UUID userId = UUID.randomUUID();
        UUID fav1 = UUID.randomUUID();
        UUID fav2 = UUID.randomUUID();

        MediaEntry media1 = new MediaEntry();
        MediaEntry media2 = new MediaEntry();

        when(favoriteRepository.findAllByUser(userId))
                .thenReturn(List.of(fav1, fav2));

        when(favoriteRepository.findMediaByFavoriteId(fav1))
                .thenReturn(media1);
        when(favoriteRepository.findMediaByFavoriteId(fav2))
                .thenReturn(media2);

        List<MediaEntry> result = favoriteService.readFavorites(userId);

        assertEquals(2, result.size());
        assertTrue(result.contains(media1));
        assertTrue(result.contains(media2));
    }
}
