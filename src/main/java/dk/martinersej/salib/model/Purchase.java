package dk.martinersej.salib.model;

import java.util.UUID;

public class Purchase {

    private final int id;
    private final UUID playerUuid;
    private final Product product;
    private final double amount;
    private final int quantity;

    public Purchase(int id, UUID playerUuid, Product product, double amount, int quantity) {
        this.id = id;
        this.playerUuid = playerUuid;
        this.product = product;
        this.amount = amount;
        this.quantity = quantity;
    }

    public int id() {
        return id;
    }

    public UUID playerUuid() {
        return playerUuid;
    }

    public Product product() {
        return product;
    }

    public double amount() {
        return amount;
    }

    public int quantity() {
        return quantity;
    }
}
