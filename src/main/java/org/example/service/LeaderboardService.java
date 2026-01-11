package org.example.service;

import org.example.dataAccess.LeaderboardRepository;
import org.example.models.entity.LeaderboardEntry;

import java.sql.SQLException;
import java.util.List;

public class LeaderboardService {

    private final LeaderboardRepository repo = new LeaderboardRepository();

    public List<LeaderboardEntry> getLeaderboard(int limit) throws SQLException {
        if(limit < 1) limit = 10;
        return repo.getTopUsers()
                .stream()
                .limit(limit)
                .toList();
    }

}
