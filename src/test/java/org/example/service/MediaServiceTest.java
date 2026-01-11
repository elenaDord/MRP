package org.example.service;

import org.example.dataAccess.RepositoryInterfaces.MediaRepositoryInterface;
import org.example.exception.InvalidInputException;
import org.example.exception.UnauthorizedOperationException;
import org.example.models.entity.MediaEntry;
import org.example.models.enums.Genre;
import org.example.models.enums.MediaType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MediaServiceTest {

    private MediaRepositoryInterface mediaRepository;
    private MediaService mediaService;

    @BeforeEach
    void setUp() {
        mediaRepository = mock(MediaRepositoryInterface.class);
        mediaService = new MediaService(mediaRepository);
    }

    /* ---------------- createNewMediaEntry ---------------- */

    @Test
    void createNewMediaEntry_success() throws SQLException {
        UUID userId = UUID.randomUUID();

        MediaEntry request = new MediaEntry(
                null,
                "Inception",
                MediaType.MOVIE,
                "Sci-Fi",
                2010,
                12,
                null,
                userId
        );

        MediaEntry saved = new MediaEntry(
                UUID.randomUUID(),
                "Inception",
                MediaType.MOVIE,
                "Sci-Fi",
                2010,
                12,
                null,
                userId
        );

        when(mediaRepository.insert(any(MediaEntry.class)))
                .thenReturn(saved);

        MediaEntry result = mediaService.createNewMediaEntry(request);

        assertNotNull(result.getMediaId());
        assertEquals("Inception", result.getTitle());
        verify(mediaRepository).insert(any(MediaEntry.class));
    }

    @ParameterizedTest
    @MethodSource("invalidCreateRequests")
    void createNewMediaEntry_invalidInput_throwsException(MediaEntry request) {
        assertThrows(
                InvalidInputException.class,
                () -> mediaService.createNewMediaEntry(request)
        );

        verifyNoInteractions(mediaRepository);
    }

    static Stream<MediaEntry> invalidCreateRequests() {
        MediaEntry missingTitle = new MediaEntry();
        missingTitle.setMediaType(MediaType.MOVIE);
        missingTitle.setAgeRestriction(12);

        MediaEntry missingType = new MediaEntry();
        missingType.setTitle("Inception");
        missingType.setAgeRestriction(12);

        MediaEntry invalidAge = new MediaEntry();
        invalidAge.setTitle("Inception");
        invalidAge.setMediaType(MediaType.MOVIE);
        invalidAge.setAgeRestriction(99);

        return Stream.of(
                null,
                missingTitle,
                missingType,
                invalidAge
        );
    }

    /* ---------------- updateMediaEntry ---------------- */

    @Test
    void updateMediaEntry_success() throws SQLException {
        UUID mediaId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        MediaEntry existing = new MediaEntry();
        existing.setMediaId(mediaId);
        existing.setTitle("Old");
        existing.setCreatedBy(userId);

        MediaEntry request = new MediaEntry();
        request.setMediaId(mediaId);
        request.setCreatedBy(userId);
        request.setTitle("New");

        when(mediaRepository.findById(mediaId))
                .thenReturn(existing)
                .thenReturn(existing);

        MediaEntry result = mediaService.updateMediaEntry(request);

        assertEquals("New", result.getTitle());
        verify(mediaRepository).updateEntry(eq(existing), any());

    }

    @Test
    void updateMediaEntry_notOwner_throwsUnauthorized() throws SQLException {
        UUID mediaId = UUID.randomUUID();

        MediaEntry existing = new MediaEntry();
        existing.setMediaId(mediaId);
        existing.setCreatedBy(UUID.randomUUID());

        when(mediaRepository.findById(mediaId)).thenReturn(existing);

        MediaEntry request = new MediaEntry();
        request.setMediaId(mediaId);
        request.setCreatedBy(UUID.randomUUID());

        assertThrows(
                UnauthorizedOperationException.class,
                () -> mediaService.updateMediaEntry(request)
        );
    }

    @Test
    void updateMediaEntry_mediaNotFound_throwsException() throws SQLException {
        UUID mediaId = UUID.randomUUID();

        MediaEntry request = new MediaEntry();
        request.setMediaId(mediaId);
        request.setCreatedBy(UUID.randomUUID());

        when(mediaRepository.findById(mediaId)).thenReturn(null);

        assertThrows(
                InvalidInputException.class,
                () -> mediaService.updateMediaEntry(request)
        );
    }

    @Test
    void updateMediaEntry_nullRequest_throwsException() {
        assertThrows(
                InvalidInputException.class,
                () -> mediaService.updateMediaEntry(null)
        );
    }

    /* ---------------- deleteMediaEntry ---------------- */

    @Test
    void deleteMediaEntry_success() throws SQLException {
        UUID mediaId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        MediaEntry existing = new MediaEntry();
        existing.setMediaId(mediaId);
        existing.setCreatedBy(userId);

        when(mediaRepository.findById(mediaId)).thenReturn(existing);

        MediaEntry result = mediaService.deleteMediaEntry(mediaId, userId);

        assertEquals(existing, result);
        verify(mediaRepository).deleteById(mediaId);
    }

    @Test
    void deleteMediaEntry_notOwner_throwsUnauthorized() throws SQLException {
        UUID mediaId = UUID.randomUUID();

        MediaEntry existing = new MediaEntry();
        existing.setMediaId(mediaId);
        existing.setCreatedBy(UUID.randomUUID());

        when(mediaRepository.findById(mediaId)).thenReturn(existing);

        assertThrows(
                UnauthorizedOperationException.class,
                () -> mediaService.deleteMediaEntry(mediaId, UUID.randomUUID())
        );

        verify(mediaRepository, never()).deleteById(any());
    }

    @Test
    void deleteMediaEntry_mediaNotFound_throwsException() throws SQLException {
        UUID mediaId = UUID.randomUUID();

        when(mediaRepository.findById(mediaId)).thenReturn(null);

        assertThrows(
                InvalidInputException.class,
                () -> mediaService.deleteMediaEntry(mediaId, UUID.randomUUID())
        );
    }

    /* ---------------- readMediaEntry ---------------- */

    @Test
    void readMediaEntry_emptyList() throws SQLException {
        UUID userId = UUID.randomUUID();

        when(mediaRepository.findAllByUser(userId))
                .thenReturn(List.of());

        List<MediaEntry> result = mediaService.readMediaEntry(userId);

        assertTrue(result.isEmpty());
    }

    @Test
    void readMediaEntry_multipleEntries() throws SQLException {
        UUID userId = UUID.randomUUID();

        MediaEntry media1 = new MediaEntry();
        MediaEntry media2 = new MediaEntry();

        when(mediaRepository.findAllByUser(userId))
                .thenReturn(List.of(media1, media2));

        List<MediaEntry> result = mediaService.readMediaEntry(userId);

        assertEquals(2, result.size());
        assertTrue(result.contains(media1));
        assertTrue(result.contains(media2));
    }

    /* ---------------- searchMedia ---------------- */

    @Test
    void searchMedia_invalidRating_throwsException() {
        assertThrows(
                InvalidInputException.class,
                () -> mediaService.searchMedia(
                        null, null, null, null, null, 6.0, null
                )
        );
    }
}
