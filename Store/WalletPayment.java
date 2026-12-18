package Store;

public class WalletPayment implements PaymentMethod {
    private final String phoneNumber;
    private double balance;

    public WalletPayment(String phoneNumber, double balance) {
        if(phoneNumber == null || !phoneNumber.matches("01[0-9]{9}"))
            throw new IllegalArgumentException("Phone number must be 11 digits starting with 01.");
        if(!(balance >= 0))
            throw new IllegalArgumentException("Balance must be greater than 0.");
        this.phoneNumber = phoneNumber;
        this.balance = balance;
    }

    @Override
    public String getName() { return "Wallet " + phoneNumber; }

    @Override
    public double calculateFee(double orderTotal) { return 0.00;}

    @Override
    public boolean pay(double amount) {
        if(amount > balance) return false;
        balance -= amount;
        return true;
    }
}
