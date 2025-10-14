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
    private LocalDateTime createdDate;
    private int likeCount;

    public Rating(UUID ratingId, UUID createdBy, int starValue, UUID mediaId, String comment) {
        this.ratingId = ratingId;
        this.createdBy = createdBy;
        this.starValue = starValue;
        this.mediaId = mediaId;
        this.comment = comment;
    }

    public UUID getRatingId() {
        return ratingId;
    }

    public UUID getCreatedBy() {
        return createdBy;
    }

    public UUID getMediaId() {
        return mediaId;
    }

    public int getStarValue() {
        return starValue;
    }

    public String getComment() {
        return comment;
    }

    public boolean isCommentVisible() {
        return commentVisible;
    }

    public void setCommentVisible(boolean commentVisible) {
        this.commentVisible = commentVisible;
    }
}
