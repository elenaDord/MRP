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


    public void deleteById(UUID favoriteId) throws SQLException {

        String sql = "DELETE FROM favorite WHERE id = ?";
        db.update(sql, favoriteId);
    }

    public MediaEntry findMediaByFavoriteId(UUID favoriteId) throws SQLException {
        String sql = """
                SELECT me.*
                FROM favorite f
                JOIN media_entries me ON f.media_id = me.id
                WHERE f.id = ?               
                """;

        try (ResultSet rs = db.query(sql, favoriteId)) {
            if (rs.next()) {
                MediaEntry media = mediaRepository.mapResultSetToMediaEntry(rs);
                media.setGenres(mediaRepository.loadGenres(media.getMediaId()));
                return media;
            } else {
                return null;
            }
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

}
