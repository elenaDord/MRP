package org.example.dataAccess;

import org.example.dataAccess.RepositoryInterfaces.FavoriteRepositoryInterface;
import org.example.models.entity.Favorite;
import org.example.models.entity.MediaEntry;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FavoriteRepository implements FavoriteRepositoryInterface {

    MediaRepository mediaRepository = new MediaRepository();

    public UUID insert(Favorite entry) throws SQLException {
        String sql = """
        INSERT INTO favorite
                (created_by_user_id, media_id)
        VALUES (?, ?)
        RETURNING id
        """;

        UUID favoriteId = db.insertReturningId(sql,
                entry.getCreatedBy(),
                entry.getMediaId()
        );

        return favoriteId;
    }

    public void deleteByUserAndMedia(UUID userId, UUID mediaId) throws SQLException {
        String sql = """
        DELETE FROM favorite
        WHERE created_by_user_id = ?
          AND media_id = ?
    """;

        db.update(sql, userId, mediaId);
    }

    public boolean existsByUserAndMedia(UUID userId, UUID mediaId) throws SQLException {
        String sql = """
        SELECT 1
        FROM favorite
        WHERE created_by_user_id = ?
          AND media_id = ?
    """;

        try (ResultSet rs = db.query(sql, userId, mediaId)) {
            return rs.next();
        }
    }


    public MediaEntry findMediaByMediaId(UUID mediaId) throws SQLException {
        String sql = """
        SELECT me.*,
               COALESCE(AVG(r.star_value), 0) AS avg_rating
        FROM media_entries me
        LEFT JOIN rating r ON r.media_id = me.id
        WHERE me.id = ?
        GROUP BY me.id
    """;

        try (ResultSet rs = db.query(sql, mediaId)) {
            if (rs.next()) {
                MediaEntry media = mediaRepository.mapResultSetToMediaEntry(rs);
                media.setGenres(mediaRepository.loadGenres(media.getMediaId()));
                return media;
            }
            return null;
        }
    }


    public List<UUID> findAllByUser(UUID userId) throws SQLException {
        String sql = """
        SELECT id
        FROM favorite
        WHERE created_by_user_id = ?
        """;

        List<UUID> mediaList = new ArrayList<>();

        try (ResultSet rs = db.query(sql, userId)) {
            while (rs.next()) {
                UUID favoriteId = (UUID) rs.getObject("id");
                mediaList.add(favoriteId);
            }
        }

        return mediaList;
    }

    public List<MediaEntry> findFavoritesByUser(UUID userId) throws SQLException {
        String sql = """
        SELECT me.*,
               COALESCE(AVG(r.star_value), 0) AS avg_rating
        FROM favorite f
        JOIN media_entries me ON f.media_id = me.id
        LEFT JOIN rating r ON r.media_id = me.id
        WHERE f.created_by_user_id = ?
        GROUP BY me.id
        ORDER BY me.title
    """;

        List<MediaEntry> result = new ArrayList<>();

        try (ResultSet rs = db.query(sql, userId)) {
            while (rs.next()) {
                MediaEntry media = mediaRepository.mapResultSetToMediaEntry(rs);
                media.setGenres(mediaRepository.loadGenres(media.getMediaId()));
                result.add(media);
            }
        }

        return result;
    }

    public int countFavoriteByUser(UUID userId) throws SQLException {

        String sql = """
                    SELECT COUNT(*)
                    FROM favorite
                    WHERE created_by_user_id = ?
                """;

        try (ResultSet rs = db.query(sql, userId)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }
}
