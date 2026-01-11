package org.example.models.entity;

import org.example.models.enums.Genre;
import org.example.models.enums.MediaType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.UUID;

public class MediaEntry {
    private UUID mediaID;
    private String title;
    private MediaType mediaType;
    private String description;
    private Integer releaseYear;
    private List<Genre> genres = new ArrayList<>();
    private Integer ageRestriction;
    private UUID createdBy;
    private Double avgRating; // nullable wenn keine Ratings

    public MediaEntry() {
    }

    public MediaEntry(UUID mediaID, String title, MediaType mediaType, String description, Integer releaseYear, int ageRestriction, List<Genre> genres, UUID createdBy) {
        this.mediaID = mediaID;
        this.title = title;
        this.mediaType = mediaType;
        this.description = description;
        this.releaseYear = releaseYear;
        this.ageRestriction = ageRestriction;
        this.genres = genres;
        this.createdBy = createdBy;
    }

    public UUID getMediaId() {
        return mediaID;
    }

    public String getTitle() {
        return title;
    }

    public MediaType getMediaType() {
        return mediaType;
    }

    public String getDescription() {
        return description;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public List<Genre> getGenres() {
        return genres;
    }

    public Integer getAgeRestriction() {
        return ageRestriction;
    }

    public void setMediaId(UUID mediaID) {
        this.mediaID = mediaID;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setMediaType(MediaType mediaType) {
        this.mediaType = mediaType;
    }

    public void setReleaseYear(Integer releaseYear) {
        this.releaseYear = releaseYear;
    }

    public void setGenres(List<Genre> genres) {
        this.genres = genres;
    }

    public void setAgeRestriction(int ageRestriction) {
        this.ageRestriction = ageRestriction;
    }

    public void setCreatedBy(UUID createdBy) {
        this.createdBy = createdBy;
    }

    public UUID getCreatedBy() {
        return createdBy;
    }

    public Double getAvgRating() {
        return avgRating;
    }

    public void setAvgRating(Double avgRating) {
        this.avgRating = avgRating;
    }
}
