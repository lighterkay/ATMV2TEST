package atm_system.interfaces;

public interface IATMService {
    boolean login(String id, String pin);
    void logout();

    // User operations
    boolean withdraw(double amount);
    boolean deposit(double amount);
    boolean transfer(String toUserId, double amount);
    double checkBalance();

    // perform role-specific action (demo)
    void performAction();

    // Start interactive console (runs main loop)
    void start();
} 
