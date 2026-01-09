package org.example.service;

import org.example.dataAccess.RecommendationRepository;
import org.example.models.entity.MediaEntry;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class RecommendationService {

    private final RecommendationRepository recommendationRepository =
            new RecommendationRepository();

    public List<MediaEntry> getRecommendationsForUser(UUID userId)
            throws SQLException {

        return recommendationRepository.findRecommendationsForUser(userId);
    }
}
