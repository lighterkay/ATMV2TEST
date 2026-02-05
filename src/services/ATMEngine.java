package atm_system.services;

import atm_system.interfaces.IATMService;
import atm_system.models.*;
import atm_system.hardware.ATMHardware;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class ATMEngine implements IATMService {
    private Account currentAccount;
    private ATMHardware hardware = new ATMHardware();
    // Simple in-memory user "database"
    private Map<String, UserAccount> userDb = new HashMap<>();

    public ATMEngine() {
        // Seed users
        userDb.put("USER_99", new UserAccount("USER_99", "1234", 1500.00));
        userDb.put("USER_100", new UserAccount("USER_100", "1234", 500.00));
    }

    @Override
    public boolean login(String id, String pin) {
        // Mock database check
        if (id.startsWith("TECH") && pin.equals("0000")) {
            currentAccount = new TechnicianAccount(id, pin);
            System.out.println("Technician logged in.");
            return true;
        } else if (id.startsWith("USER")) {
            UserAccount dbUser = userDb.get(id);
            if (dbUser != null && dbUser.validatePin(pin)) {
                currentAccount = dbUser; // use stored account so changes persist
                System.out.println("User logged in.");
                return true;
            }
        }
        System.out.println("Login failed for " + id);
        return false;
    }

    @Override
    public void performAction() {
        if (currentAccount instanceof UserAccount user) {
            System.out.println("User session active. Use the interactive menu for actions.");
        } else if (currentAccount instanceof TechnicianAccount) {
            System.out.println("\n--- Technician View ---");
            hardware.showStatus();
        } else {
            System.out.println("No account logged in.");
        }
    }

    @Override
    public boolean withdraw(double amount) {
        if (!(currentAccount instanceof UserAccount user)) {
            System.out.println("Withdraw failed: not a user session.");
            return false;
        }
        if (amount <= 0) { System.out.println("Invalid amount."); return false; }
        if (user.getBalance() < amount) { System.out.println("Insufficient funds."); return false; }
        user.setBalance(user.getBalance() - amount);
        System.out.println("Withdraw successful. New balance: $" + user.getBalance());
        return true;
    }

    @Override
    public boolean deposit(double amount) {
        if (!(currentAccount instanceof UserAccount user)) {
            System.out.println("Deposit failed: not a user session.");
            return false;
        }
        if (amount <= 0) { System.out.println("Invalid amount."); return false; }
        user.setBalance(user.getBalance() + amount);
        System.out.println("Deposit successful. New balance: $" + user.getBalance());
        return true;
    }

    @Override
    public boolean transfer(String toUserId, double amount) {
        if (!(currentAccount instanceof UserAccount user)) {
            System.out.println("Transfer failed: not a user session.");
            return false;
        }
        if (amount <= 0) { System.out.println("Invalid amount."); return false; }
        if (user.getBalance() < amount) { System.out.println("Insufficient funds."); return false; }
        UserAccount toUser = userDb.get(toUserId);
        if (toUser == null) {
            System.out.println("Transfer failed: destination user not found.");
            return false;
        }
        user.setBalance(user.getBalance() - amount);
        toUser.setBalance(toUser.getBalance() + amount);
        System.out.println("Transfer successful. Your new balance: $" + user.getBalance());
        return true;
    }

    @Override
    public double checkBalance() {
        if (!(currentAccount instanceof UserAccount user)) {
            System.out.println("Check balance failed: not a user session.");
            return -1;
        }
        return user.getBalance();
    }

    @Override
    public void logout() {
        currentAccount = null;
        System.out.println("Logged out.");
    }

    @Override
    public void start() {
        Scanner sc = new Scanner(System.in);
        System.out.println("Welcome to the ATM system");
        boolean exit = false;
        while (!exit) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1) Technician login");
            System.out.println("2) User login");
            System.out.println("3) Exit");
            System.out.print("Select an option: ");
            String opt = sc.nextLine().trim();
            switch (opt) {
                case "1":
                    System.out.print("Technician ID: ");
                    String techId = sc.nextLine().trim();
                    System.out.print("PIN: ");
                    String techPin = sc.nextLine().trim();
                    if (login(techId, techPin) && currentAccount instanceof TechnicianAccount) {
                        technicianMenu(sc);
                    } else {
                        System.out.println("Technician login failed.");
                    }
                    logout();
                    break;
                case "2":
                    System.out.print("User ID: ");
                    String userId = sc.nextLine().trim();
                    System.out.print("PIN: ");
                    String userPin = sc.nextLine().trim();
                    if (login(userId, userPin) && currentAccount instanceof UserAccount) {
                        userMenu(sc);
                    } else {
                        System.out.println("User login failed.");
                    }
                    logout();
                    break;
                case "3":
                    exit = true;
                    System.out.println("Exiting. Goodbye.");
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
        sc.close();
    }

    private void technicianMenu(Scanner sc) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Technician Menu ---");
            System.out.println("1) View hardware status");
            System.out.println("2) Edit hardware");
            System.out.println("3) Manage users");
            System.out.println("4) Back to main menu");
            System.out.print("Select: ");
            String opt = sc.nextLine().trim();
            switch (opt) {
                case "1":
                    hardware.showStatus();
                    break;
                case "2":
                    technicianHardwareMenu(sc);
                    break;
                case "3":
                    manageUsersMenu(sc);
                    break;
                case "4":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void technicianHardwareMenu(Scanner sc) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Edit Hardware ---");
            System.out.println("1) Set paper level");
            System.out.println("2) Set ink level");
            System.out.println("3) Refill paper to 100%");
            System.out.println("4) Refill ink to 100%");
            System.out.println("5) Back");
            System.out.print("Select: ");
            String opt = sc.nextLine().trim();
            switch (opt) {
                case "1":
                    System.out.print("Enter paper level (0-100): ");
                    try {
                        int level = Integer.parseInt(sc.nextLine().trim());
                        hardware.setPaperLevel(level);
                        System.out.println("Paper level set to " + hardware.getPaperLevel() + "%");
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid number.");
                    }
                    break;
                case "2":
                    System.out.print("Enter ink level (0-100): ");
                    try {
                        int level = Integer.parseInt(sc.nextLine().trim());
                        hardware.setInkLevel(level);
                        System.out.println("Ink level set to " + hardware.getInkLevel() + "%");
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid number.");
                    }
                    break;
                case "3":
                    hardware.refillPaper();
                    System.out.println("Paper refilled.");
                    break;
                case "4":
                    hardware.refillInk();
                    System.out.println("Ink refilled.");
                    break;
                case "5":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void manageUsersMenu(Scanner sc) {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Manage Users ---");
            System.out.println("1) List users");
            System.out.println("2) Add user");
            System.out.println("3) Edit user");
            System.out.println("4) Delete user");
            System.out.println("5) Back");
            System.out.print("Select: ");
            String opt = sc.nextLine().trim();
            switch (opt) {
                case "1":
                    if (userDb.isEmpty()) {
                        System.out.println("No users.");
                    } else {
                        System.out.println("Users:");
                        userDb.values().forEach(u -> System.out.println("- " + u.getId() + " : $" + u.getBalance()));
                    }
                    break;
                case "2":
                    System.out.print("New user ID: ");
                    String newId = sc.nextLine().trim();
                    if (userDb.containsKey(newId)) {
                        System.out.println("User already exists.");
                        break;
                    }
                    System.out.print("PIN: ");
                    String pin = sc.nextLine().trim();
                    System.out.print("Initial balance: ");
                    double init = parseAmount(sc.nextLine());
                    if (init < 0) { System.out.println("Invalid amount."); break; }
                    userDb.put(newId, new UserAccount(newId, pin, init));
                    System.out.println("User added.");
                    break;
                case "3":
                    System.out.print("User ID to edit: ");
                    String editId = sc.nextLine().trim();
                    UserAccount user = userDb.get(editId);
                    if (user == null) { System.out.println("User not found."); break; }
                    System.out.println("1) Set balance");
                    System.out.println("2) Reset PIN");
                    System.out.print("Select: ");
                    String eopt = sc.nextLine().trim();
                    if ("1".equals(eopt)) {
                        System.out.print("New balance: ");
                        double bal = parseAmount(sc.nextLine());
                        if (bal < 0) { System.out.println("Invalid amount."); break; }
                        user.setBalance(bal);
                        System.out.println("Balance updated.");
                    } else if ("2".equals(eopt)) {
                        System.out.print("New PIN: ");
                        String newPin = sc.nextLine().trim();
                        user.setPin(newPin);
                        System.out.println("PIN reset.");
                    } else {
                        System.out.println("Invalid option.");
                    }
                    break;
                case "4":
                    System.out.print("User ID to delete: ");
                    String delId = sc.nextLine().trim();
                    if (userDb.remove(delId) != null) {
                        System.out.println("User deleted.");
                    } else {
                        System.out.println("User not found.");
                    }
                    break;
                case "5":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void userMenu(Scanner sc) {
        boolean done = false;
        while (!done) {
            System.out.println("\n--- User Menu ---");
            System.out.println("1) Check balance");
            System.out.println("2) Withdraw");
            System.out.println("3) Deposit");
            System.out.println("4) Transfer");
            System.out.println("5) Logout to main menu");
            System.out.print("Select: ");
            String opt = sc.nextLine().trim();
            switch (opt) {
                case "1":
                    System.out.println("Balance: $" + checkBalance());
                    break;
                case "2":
                    System.out.print("Amount to withdraw: ");
                    double wamt = parseAmount(sc.nextLine());
                    if (wamt > 0) withdraw(wamt);
                    break;
                case "3":
                    System.out.print("Amount to deposit: ");
                    double damt = parseAmount(sc.nextLine());
                    if (damt > 0) deposit(damt);
                    break;
                case "4":
                    System.out.print("Recipient user ID: ");
                    String to = sc.nextLine().trim();
                    System.out.print("Amount to transfer: ");
                    double tamt = parseAmount(sc.nextLine());
                    if (tamt > 0) transfer(to, tamt);
                    break;
                case "5":
                    done = true;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private double parseAmount(String input) {
        try {
            return Double.parseDouble(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number format.");
            return -1;
        }
    }
}