package Store;

import java.math.BigDecimal;

public class BulkProduct extends Product {
    private final int bulkThreshold;
    private final double discountPercent;

    public BulkProduct(String id, String name, double basePrice, int bulkThreshold, double discountPercent) {
        super(id, name, basePrice);
        if(bulkThreshold<2) throw new IllegalArgumentException("Bulk threshold must be at least 2.");
        if(!(discountPercent>0 && discountPercent<=50)) throw new IllegalArgumentException("Discount percentage must be between 0.0 and 50.");
        this.bulkThreshold = bulkThreshold;
        this.discountPercent = discountPercent;
    }

    @Override
    public double calculateItemTotal(int quantity) {
        checkQuantity(quantity);
        double total = quantity * getBasePrice();
        if(quantity>=bulkThreshold) total -= total * discountPercent/100;
        return total;
    }

    @Override
    public String getPricingNote() {
        String percent = BigDecimal.valueOf(discountPercent).stripTrailingZeros().toPlainString();
        return percent + "% off when buying " + bulkThreshold + " or more.";
    }
}


