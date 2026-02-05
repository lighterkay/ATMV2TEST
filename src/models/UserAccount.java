package atm_system.models;

public class UserAccount extends Account {
    private double balance;

    public UserAccount(String id, String pin, double initialBalance) {
        super(id, pin);
        this.balance = initialBalance;
    }

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
}