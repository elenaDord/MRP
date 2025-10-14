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
    private LocalDateTime releaseDate;
    private List<Genre> genres = new ArrayList<>();
    private int ageRestriction;
    private User createdBy;
    private LocalDateTime creationDate;
    //AverageRating?


    public MediaEntry(UUID mediaID, String title, MediaType mediaType, String description, LocalDateTime releaseDate, int ageRestriction, List<Genre> genres, User createdBy) {
        this.mediaID = mediaID;
        this.title = title;
        this.mediaType = mediaType;
        this.description = description;
        this.releaseDate = releaseDate;
        this.ageRestriction = ageRestriction;
        this.genres = genres;
        this.createdBy = createdBy;
        this.creationDate = LocalDateTime.now();
    }


}
