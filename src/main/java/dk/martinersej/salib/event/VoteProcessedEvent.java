package dk.martinersej.salib.event;

import dk.martinersej.salib.model.Vote;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class VoteProcessedEvent extends Event {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final Vote vote;

    public VoteProcessedEvent(Vote vote) {
        this.vote = vote;
    }

    public Vote getVote() {
        return vote;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}
