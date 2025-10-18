package org.example.models.dto.request;

import org.example.models.enums.Genre;
import org.example.models.enums.MediaType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class MediaRequest {
    private UUID mediaId;                // neu: zur Identifikation beim Update
    private String title;
    private String description;
    private MediaType mediaType;
    private Integer ageRestriction;      // nullable für Patch
    private UUID createdBy;              // kann beim Create benutzt werden; beim Update nutzen wir userId aus Token
    private LocalDateTime createdDate;
    private LocalDateTime releaseDate;
    private List<Genre> genres;          // nullable => nur ändern, wenn nicht null

    public MediaRequest() {}

    public MediaRequest(List<Genre> genres, UUID createdBy, Integer ageRestriction, MediaType mediaType, String description, String title, LocalDateTime createdDate, LocalDateTime releaseDate, UUID mediaId) {
        this.genres = genres;
        this.createdBy = createdBy;
        this.ageRestriction = ageRestriction;
        this.mediaType = mediaType;
        this.description = description;
        this.title = title;
        this.createdDate = createdDate;
        this.releaseDate = releaseDate;
        this.mediaId = mediaId;
    }

    // --- setters ---
    public void setMediaId(UUID mediaId) { this.mediaId = mediaId; }
    public void setDescription(String description) { this.description = description; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }
    public void setTitle(String title) { this.title = title; }
    public void setMediaType(MediaType mediaType) { this.mediaType = mediaType; }
    public void setAgeRestriction(Integer ageRestriction) { this.ageRestriction = ageRestriction; }
    public void setCreatedBy(UUID createdBy) { this.createdBy = createdBy; }
    public void setGenres(List<Genre> genres) { this.genres = genres; }
    public void setReleaseDate(LocalDateTime releaseDate) { this.releaseDate = releaseDate; }

    // --- getters ---
    public UUID getMediaId() { return mediaId; }
    public String getTitle() { return title; }
    public LocalDateTime getCreatedDate() { return createdDate; }
    public MediaType getMediaType() { return mediaType; }
    public String getDescription() { return description; }
    public Integer getAgeRestriction() { return ageRestriction; }
    public UUID getCreatedBy() { return createdBy; }
    public List<Genre> getGenres() { return genres; }
    public LocalDateTime getReleaseDate() { return releaseDate; }
}
