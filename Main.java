import Store.*;
import java.util.Locale;
import java.util.Scanner;
import java.util.List;


public class Main {
    private static final Scanner scan = new Scanner(System.in);
    private static final Store store = new Store();

    //I used ai just to help me format the outputs
    //helpers
    private static void printMenu(){
        System.out.println("\n===== ShopEase Order Manager =====\n1. View products\n2. Create new order\n"
                + "3. Add product to order\n4. Remove product from order\n5. View order details\n"
                + "6. Pay for order\n7. Ship order\n8. Mark order as delivered\n9. Cancel order\n"
                + "10. View all orders\n0. Exit");
    }

    private static String ask(String prompt){
        System.out.print(prompt);
        if(!scan.hasNextLine()) System.exit(0);
        return scan.nextLine().strip();
    }

    private static String money(double amount){
        return String.format(Locale.US,"%.2f", amount);
    }

    private static Order askOrder(){
        return store.findOrder(ask("Enter order id: "));
    }

    private static double askAmount(String prompt){
        double value = Double.parseDouble(ask(prompt));
        if(!Double.isFinite(value)) throw new NumberFormatException();
        return value;
    }

    private static PaymentMethod createPaymentMethod(int choice){
        switch(choice){
            case 1: return new CashOnDelivery();
            case 2: return new CardPayment(ask("Card holder name: "),ask("Card number: "),askAmount("Available limit: "));
            case 3: return new WalletPayment(ask("Phone number: "), askAmount("Balance: "));
            default: throw new IllegalArgumentException("Invalid payment method. Please choose 1, 2 or 3.");
        }
    }


    //actual functions
    private static void viewProducts(){
        System.out.println("--- Product Catalog ---");
        System.out.printf("%-4s %-18s %8s  %s%n", "ID", "Name", "Price", "Pricing");
        for (Product p : store.getCatalog())
            System.out.printf("%-4s %-18s %8s  %s%n", p.getId(), p.getName(), money(p.getBasePrice()), p.getPricingNote());
    }

    private static void createOrder(){
        Order o = store.createOrder(ask("Customer name: "));
        System.out.println("Order " + o.getOrderId() + " created for " + o.getCustomerName() + ". Status: " + o.getStatus());
    }

    private static void addProduct(){
        Order o = askOrder();
        Product p = store.findProduct(ask("Product ID: "));
        int quantity = Integer.parseInt(ask("Quantity: "));
        OrderItem item = o.addItem(p, quantity);
        System.out.println("Added " + quantity + " x " + p.getName() + " to "+ o.getOrderId()
                + ". Now quantity " + item.getQuantity() + ", line total " + money(item.getTotal()));
    }

    private static void removeProduct(){
        Order o = askOrder();
        Product p = store.findProduct(ask("Product ID: "));
        o.removeItem(p.getId());
        System.out.println("Removed " + p.getId() + " from "+ o.getOrderId() + ". New total: " + money(o.calculateTotal()));
    }

    private static void viewOrder(){
        Order o = askOrder();
        System.out.println("----------------------------------------------");
        System.out.println("Order: " + o.getOrderId() + " Customer: " + o.getCustomerName());
        System.out.println("Status: " + o.getStatus() + " (" + o.getStatus().getLabel() + ") ");
        System.out.println("----------------------------------------------");
        List<OrderItem> items = o.getItems();
        if(items.isEmpty()) System.out.println("(no items yet)");
        else System.out.printf("%-3s %-18s %4s %11s%n", "#", "Product", "Qty", "Line Total");
        int cnt = 1;
        for(OrderItem item : items){
            System.out.printf("%-3d %-18s %4d %11s%n", cnt++, item.getProduct().getName(), item.getQuantity(), money(item.getTotal()));
        }
        System.out.println("----------------------------------------------");
        System.out.println("Order Total: " +  money(o.calculateTotal()));
        if(!o.getPaymentMethodName().isEmpty()){
            System.out.println("Paid with: " + o.getPaymentMethodName());
            System.out.println("Fee: " + money(o.getPaymentFee()) +
                    " | Amount charged: " + money(o.getAmountPaid()));
        }
    }

    private static void payOrder(){
        Order o = askOrder();
        System.out.println("Order total: " +  money(o.calculateTotal()));
        System.out.println("Payment method: 1. Cash on Delivery 2. Card 3. Wallet");
        PaymentMethod method = createPaymentMethod(Integer.parseInt(ask("Choose method: ")));
        if(o.pay(method)){
            System.out.println("Payment successful with " + method.getName() + ".");
            System.out.println("Order total: " +  money(o.calculateTotal()) + " | Fee: " + money(o.getPaymentFee())
                    + " | Amount charged: " + money(o.getAmountPaid()));
            System.out.println("Order " + o.getOrderId() + " is now "+ o.getStatus() + ".");
        }else{
            System.out.println("Payment declined by " + method.getName() + ". Order " +
                    o.getOrderId() + " is still "+ o.getStatus() + ".");
        }
    }

    private static void shipOrder(){
        Order o = askOrder();
        o.ship();
        System.out.println("Order " + o.getOrderId() + " is now " + o.getStatus() + ".");
    }

    private static void deliverOrder(){
        Order o = askOrder();
        o.deliver();
        System.out.println("Order " + o.getOrderId() + " is now " + o.getStatus() + ".");
    }

    private static void cancelOrder(){
        Order o = askOrder();
        double refund = o.cancel();
        System.out.println("Order " + o.getOrderId() + " is now " + o.getStatus() + ".");
        if (refund > 0){
            System.out.println("Refund: " + money(refund) + " " +
                    "(the payment fee of " + money(o.getPaymentFee()) + " is not refunded)");
        }else System.out.println("No refund is needed.");
    }

    private static void viewAllOrders(){
        List<Order> orders = store.getAllOrders();
        if(orders.isEmpty()){
            System.out.println("No orders yet.");
            return;
        }
        System.out.println("--- All Orders ---");
        System.out.printf("%-9s %-18s %5s %10s  %s%n", "Order ID", "Customer", "Lines", "Total", "Status");
        for (Order o : orders)
            System.out.printf("%-9s %-18s %5d %10s  %s%n", o.getOrderId(), o.getCustomerName(),
                    o.getItems().size(), money(o.calculateTotal()), o.getStatus());
    }



    static void main(String[] args) {
        while(true){
            printMenu();
            try{
                int choice = Integer.parseInt(ask("Choose an option: "));
                switch(choice){
                    case 1: viewProducts(); break;
                    case 2: createOrder(); break;
                    case 3: addProduct(); break;
                    case 4: removeProduct(); break;
                    case 5: viewOrder();  break;
                    case 6: payOrder(); break;
                    case 7: shipOrder();  break;
                    case 8: deliverOrder();  break;
                    case 9: cancelOrder();  break;
                    case 10: viewAllOrders();  break;
                    case 0: System.out.println("Goodbye!"); return;
                    default:
                        System.out.println("Error: Invalid option. Please choose a number from the menu.");
                }
            }catch (NumberFormatException e){
                System.out.println("Error: Please enter a valid number.");
            }catch (IllegalArgumentException | IllegalStateException e){
                System.out.println("Error: " +  e.getMessage());
            }
        }
    }
}