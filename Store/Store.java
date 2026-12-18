package Store;

import java.util.ArrayList;
import java.util.List;

public class Store {
    private final List<Product> catalog = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();
    private int nextOrderNumber = 1001;

    public Store(){
        catalog.add(new RegularProduct("P1", "Wireless Mouse", 350));
        catalog.add(new BulkProduct("P2", "USB-C Cable", 120, 5, 10));
        catalog.add(new FragileProduct("P3", "Glass Vase", 480, 30));
        catalog.add(new BulkProduct("P4", "Notebook A5", 45, 10, 15));
        catalog.add(new RegularProduct("P5", "Desk Lamp", 900));
        catalog.add(new FragileProduct("P6", "Ceramic Mug Set", 260, 20));
    }

    public List<Product> getCatalog() { return List.copyOf(catalog); }
    public List<Order> getAllOrders() { return List.copyOf(orders); }

    public Product findProduct(String productId){
        String id = productId == null ? "" : productId.strip();
        for(Product p : catalog){
            if(p.getId().equalsIgnoreCase(id)){ return p; }
        }
        throw new IllegalArgumentException("Product not found: " + id);
    }

    public Order createOrder(String customerName) {
        Order order = new Order("ORD-" +  nextOrderNumber, customerName);
        orders.add(order);
        nextOrderNumber++;
        return order;
    }

    public Order findOrder(String orderId){
        String id = orderId == null ? "" : orderId.strip();
        for(Order o : orders){
            if (o.getOrderId().equalsIgnoreCase(id)) { return o; }
        }
        throw new IllegalArgumentException("Order not found: " + id);
    }
}
