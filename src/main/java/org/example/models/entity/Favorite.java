package org.example.models.entity;

import java.util.UUID;

public class Favorite {

    private UUID favoriteId;
    private UUID createdByUserId;
    private UUID mediaId;

    public Favorite(UUID favouriteId, UUID createdByUserId, UUID mediaId) {
        this.favoriteId = favouriteId;
        this.createdByUserId = createdByUserId;
        this.mediaId = mediaId;
    }

    public Favorite() {
    }

    public void setFavoriteId(UUID favoriteId) {
        this.favoriteId = favoriteId;
    }

    public UUID getFavoriteId() {
        return favoriteId;
    }

    public UUID getCreatedBy() {
        return createdByUserId;
    }

    public UUID getMediaId() {
        return mediaId;
    }

    public void setMediaId(UUID mediaId) {
        this.mediaId = mediaId;
    }
    public void setCreatedByUserId(UUID createdByUserId) {
        this.createdByUserId = createdByUserId;
    }

    public void setCreatedBy(UUID userId) {
        this.createdByUserId = userId;
    }
}
