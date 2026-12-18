package Store;

import java.util.ArrayList;
import java.util.List;

public class Order {
    private final String orderId;
    private final String customerName;
    private final List<OrderItem> items = new ArrayList<>();
    private OrderStatus status = OrderStatus.PENDING;
    private String paymentMethodName = "";
    private double paymentFee;
    private double amountPaid;

    public Order(String orderId, String customerName){
        if(customerName == null || customerName.isBlank()) throw new IllegalArgumentException("Customer name cannot be empty");
        this.orderId = orderId;
        this.customerName = customerName;
    }

    public String getOrderId() { return orderId; }
    public String getCustomerName() { return customerName; }
    public OrderStatus getStatus() { return status; }
    public String  getPaymentMethodName() { return paymentMethodName; }
    public double getPaymentFee() { return paymentFee; }
    public double getAmountPaid() { return amountPaid; }
    public List<OrderItem> getItems() { return List.copyOf(items); }

    public OrderItem addItem(Product product, int quantity) {
        checkPending();
        OrderItem newItem = new OrderItem(product, quantity);
        OrderItem existing = findItem(product.getId());
        if (existing == null){
            items.add(newItem);
            return newItem;
        }
        existing.increaseQuantity(quantity);
        return  existing;
    }

    public void removeItem (String productId){
        checkPending();
        OrderItem item = findItem(productId);
        if (item == null)
            throw new IllegalArgumentException("Product " + productId + " is not in order " + orderId + ".");
        items.remove(item);
    }

    public double calculateTotal(){
        double total = 0;
        for (OrderItem item : items) total += item.getTotal();
        return total;
    }

    public boolean pay(PaymentMethod method){
        if (method == null) throw new IllegalArgumentException("Payment method is required.");
        checkCanMoveTo(OrderStatus.PAID);
        if(items.isEmpty()) throw new IllegalStateException("Cannot pay for an empty order.");

        double total = calculateTotal();
        double fee = method.calculateFee(total);
        if (!method.pay(total + fee)) return false;

        paymentMethodName = method.getName();
        paymentFee = fee;
        amountPaid = total + fee;
        status = OrderStatus.PAID;
        return true;
    }

    public void ship() { moveTo(OrderStatus.SHIPPED); }

    public void deliver() { moveTo(OrderStatus.DELIVERED); }

    public double cancel(){
        double refund = status == OrderStatus.PAID ? calculateTotal() : 0.00;
        moveTo(OrderStatus.CANCELLED);
        return refund;
    }

    private void checkCanMoveTo(OrderStatus next){
        if (!status.canMoveTo(next))
            throw new IllegalStateException("Cannot move order " + orderId + " from " + status + " to " + next + ".");
    }


    private void checkPending() {
        if (status != OrderStatus.PENDING)
            throw new IllegalArgumentException("Items can only be changed while the order is PENDING. Current status: " + status);
    }

    private OrderItem findItem(String productId){
        for (OrderItem item : items)
            if(item.getProduct().getId().equalsIgnoreCase(productId)) return item;
        return null;
    }

    private void moveTo(OrderStatus next){
        checkCanMoveTo(next);
        status = next;
    }
}
