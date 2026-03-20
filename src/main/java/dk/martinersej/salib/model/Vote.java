package dk.martinersej.salib.model;

import java.util.UUID;

public class Vote {

    private final String id;
    private final UUID playerUuid;
    private final long date;

    public Vote(String id, UUID playerUuid, long date) {
        this.id = id;
        this.playerUuid = playerUuid;
        this.date = date;
    }

    public String id() {
        return id;
    }

    public UUID playerUuid() {
        return playerUuid;
    }

    public long date() {
        return date;
    }
}
