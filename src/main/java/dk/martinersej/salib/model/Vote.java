package dk.martinersej.salib.model;

import java.util.UUID;

public class Vote {

    private final int id;
    private final UUID playerUuid;
    private final long date;

    public Vote(int id, UUID playerUuid, long date) {
        this.id = id;
        this.playerUuid = playerUuid;
        this.date = date;
    }

    public int id() {
        return id;
    }

    public UUID playerUuid() {
        return playerUuid;
    }

    public long date() {
        return date;
    }
}
