package org.example.dataAccess.RepositoryInterfaces;

import org.example.models.entity.LeaderboardEntry;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public interface LeaderboardRepositoryInterface extends DataBaseInstace{
    public List<LeaderboardEntry> getTopUsers() throws SQLException;
    public int getRankForUser(UUID userId) throws SQLException;
}
