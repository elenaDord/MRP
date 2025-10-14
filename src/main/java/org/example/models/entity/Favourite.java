package org.example.models.entity;

import java.time.LocalDateTime;
import java.util.UUID;

public class Favourite {

    private UUID favouriteId;
    private UUID UserId;
    private UUID MediaId;
    private LocalDateTime addedAt;

    public UUID getFavouriteId() {
        return favouriteId;
    }

    public UUID getUserId() {
        return UserId;
    }

    public UUID getMediaId() {
        return MediaId;
    }
}
