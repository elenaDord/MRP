package org.example.dataAccess.RepositoryInterfaces;

import org.example.models.entity.Favorite;
import org.example.models.entity.MediaEntry;
import org.example.models.enums.Genre;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public interface FavoriteRepositoryInterface extends DataBaseInstace{
    public UUID insert(Favorite entry) throws SQLException;
    public void deleteById(UUID favoriteId) throws SQLException;
    public MediaEntry findMediaByFavoriteId(UUID favoriteId) throws SQLException;
    public List<UUID> findAllByUser(UUID userId) throws SQLException;
}
