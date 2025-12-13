package org.example.models.entity;

import java.time.LocalDateTime;
import java.util.UUID;

public class Rating {

    private UUID ratingId;
    private UUID createdBy;
    private UUID mediaId;

    private int starValue;
    private String comment;

    private boolean commentVisible;
    private LocalDateTime createdAt;

    private int likeCount;

    // =========================
    // REQUIRED FOR JSON PARSING
    // =========================
    public Rating() {
    }

    // =========================
    // OPTIONAL CONSTRUCTOR
    // =========================
    public Rating(UUID ratingId,
                  UUID createdBy,
                  int starValue,
                  UUID mediaId,
                  String comment) {

        this.ratingId = ratingId;
        this.createdBy = createdBy;
        this.starValue = starValue;
        this.mediaId = mediaId;
        this.comment = comment;
    }

    // =========================
    // GETTERS & SETTERS
    // =========================

    public UUID getRatingId() {
        return ratingId;
    }

    public void setRatingId(UUID ratingId) {
        this.ratingId = ratingId;
    }

    public UUID getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UUID createdBy) {
        this.createdBy = createdBy;
    }

    public UUID getMediaId() {
        return mediaId;
    }

    public void setMediaId(UUID mediaId) {
        this.mediaId = mediaId;
    }

    public int getStarValue() {
        return starValue;
    }

    public void setStarValue(int starValue) {
        this.starValue = starValue;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public boolean isCommentVisible() {
        return commentVisible;
    }

    public void setCommentVisible(boolean commentVisible) {
        this.commentVisible = commentVisible;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public int getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(int likeCount) {
        this.likeCount = likeCount;
    }
}
