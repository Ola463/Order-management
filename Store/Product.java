package Store;

public abstract class Product {
    private final String id;
    private final String name;
    private final double basePrice;

    public Product(String id, String name, double basePrice) {
        if(id == null || id.isBlank()) throw new IllegalArgumentException("Product id cannot be empty.");
        if(name == null || name.isBlank()) throw new IllegalArgumentException("Product name cannot be empty.");
        if(!(basePrice>0))  throw new IllegalArgumentException("Base price must be greater than zero.");
        this.id = id;
        this.name = name;
        this.basePrice = basePrice;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getBasePrice() { return basePrice; }

    public abstract double calculateItemTotal(int quantity);
    public abstract String getPricingNote();

    protected void checkQuantity(int quantity) {
        if(quantity < 1) throw new IllegalArgumentException("Quantity must be at least 1.");
    }
}

