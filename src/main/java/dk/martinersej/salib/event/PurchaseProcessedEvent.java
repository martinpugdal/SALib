package dk.martinersej.salib.event;

import dk.martinersej.salib.model.Purchase;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class PurchaseProcessedEvent extends Event {

    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final Purchase purchase;

    public PurchaseProcessedEvent(Purchase purchase) {
        this.purchase = purchase;
    }

    public Purchase getPurchase() {
        return purchase;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}
