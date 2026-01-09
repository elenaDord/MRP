package org.example.service;

import org.example.dataAccess.RepositoryInterfaces.MediaRepositoryInterface;
import org.example.exception.InvalidInputException;
import org.example.exception.UnauthorizedOperationException;
import org.example.models.entity.MediaEntry;
import org.example.models.enums.MediaType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;

import java.sql.SQLException;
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
        verify(mediaRepository, times(1)).insert(any(MediaEntry.class));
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
        MediaEntry nullRequest = null;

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
                nullRequest,
                missingTitle,
                missingType,
                invalidAge
        );
    }

    @Test
    void updateMediaEntry_notOwner_throwsUnauthorized() throws SQLException {
        UUID mediaId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        UUID otherUser = UUID.randomUUID();

        MediaEntry existing = new MediaEntry();
        existing.setMediaId(mediaId);
        existing.setCreatedBy(ownerId);

        when(mediaRepository.findById(mediaId)).thenReturn(existing);

        MediaEntry request = new MediaEntry();
        request.setMediaId(mediaId);
        request.setCreatedBy(otherUser);

        assertThrows(
                UnauthorizedOperationException.class,
                () -> mediaService.updateMediaEntry(request)
        );
    }

    @Test
    void deleteMediaEntry_notOwner_throwsUnauthorized() throws SQLException {
        UUID mediaId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        UUID otherUser = UUID.randomUUID();

        MediaEntry existing = new MediaEntry();
        existing.setMediaId(mediaId);
        existing.setCreatedBy(ownerId);

        when(mediaRepository.findById(mediaId)).thenReturn(existing);

        assertThrows(
                UnauthorizedOperationException.class,
                () -> mediaService.deleteMediaEntry(mediaId, otherUser)
        );

        verify(mediaRepository, never()).deleteById(any());
    }

}
