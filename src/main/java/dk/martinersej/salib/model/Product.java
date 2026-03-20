package dk.martinersej.salib.model;

public class Product {

    private final String id;
    private final String name;
    private final double price;
    private final String type;
    private final int duration;
    private final int quantity;

    public Product(String id, String name, double price, String type, int duration, int quantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.type = type;
        this.duration = duration;
        this.quantity = quantity;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public double price() {
        return price;
    }

    public String type() {
        return type;
    }

    public int duration() {
        return duration;
    }

    public int quantity() {
        return quantity;
    }
}
