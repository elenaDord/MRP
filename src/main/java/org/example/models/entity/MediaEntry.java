package org.example.models.entity;

import org.example.models.enums.Genre;
import org.example.models.enums.MediaType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

public class MediaEntry {
    private String mediaID;
    private String title;
    private MediaType mediaType;
    private String description;
    private LocalDateTime releaseDate;
    private List<Genre> genres = new ArrayList<>();
    private int ageRestriction;
    private User createdBy;
    private LocalDateTime creationDate;
    //AverageRating?


}
