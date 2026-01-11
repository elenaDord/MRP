package org.example.dataAccess;

import org.example.dataAccess.RepositoryInterfaces.LeaderboardRepositoryInterface;
import org.example.models.entity.LeaderboardEntry;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LeaderboardRepository implements LeaderboardRepositoryInterface {

    public List<LeaderboardEntry> getTopUsers() throws SQLException {

        ResultSet rs = db.query(
                """
                SELECT
                    u.id,
                    u.username,
                    COUNT(DISTINCT r.id) * 3 +
                    COUNT(DISTINCT f.id) AS score,
                    COUNT(DISTINCT r.id) AS ratings,
                    COUNT(DISTINCT f.id) AS favorites
                FROM app_user u
                LEFT JOIN rating r ON r.created_by = u.id
                LEFT JOIN favorite f ON f.created_by_user_id = u.id
                GROUP BY u.id, u.username
                ORDER BY score DESC
                """
        );

        List<LeaderboardEntry> list = new ArrayList<>();
        while (rs.next()) {
            list.add(new LeaderboardEntry(
                    rs.getObject("id", UUID.class),
                    rs.getString("username"),
                    rs.getInt("score"),
                    rs.getInt("ratings"),
                    rs.getInt("favorites")
            ));
        }

        return list;
    }


    public int getRankForUser(UUID userId) throws SQLException {
        ResultSet rs = db.query(
                """
                SELECT rank FROM (
                    SELECT u.id,
                           RANK() OVER (ORDER BY
                               COUNT(DISTINCT r.id) * 3 +
                               COUNT(DISTINCT f.id) DESC) AS rank
                    FROM app_user u
                    LEFT JOIN rating r ON r.created_by = u.id
                    LEFT JOIN favorite f ON f.created_by_user_id = u.id
                    GROUP BY u.id
                ) ranked WHERE id = ?
                """,
                userId
        );

        return rs.next() ? rs.getInt("rank") : -1;
    }
}
