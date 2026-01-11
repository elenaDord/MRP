package org.example.dataAccess.RepositoryInterfaces;

import org.example.models.entity.Favorite;
import org.example.models.entity.MediaEntry;
import org.example.models.enums.Genre;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public interface FavoriteRepositoryInterface extends DataBaseInstace{
    public UUID insert(Favorite entry) throws SQLException;
    public MediaEntry findMediaByMediaId(UUID mediaId) throws SQLException;
    public List<UUID> findAllByUser(UUID userId) throws SQLException;
    public int countFavoriteByUser(UUID userId) throws SQLException;
    public boolean existsByUserAndMedia(UUID userId, UUID mediaId) throws SQLException;
    public void deleteByUserAndMedia(UUID userId, UUID mediaId) throws SQLException;
    public List<MediaEntry> findFavoritesByUser(UUID userId) throws SQLException;
}
