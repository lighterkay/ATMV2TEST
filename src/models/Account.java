package atm_system.models;

public abstract class Account {
    private String id;
    private String pin;

    public Account(String id, String pin) {
        this.id = id;
        this.pin = pin;
    }

    public String getId() { return id; }
    public boolean validatePin(String inputPin) { return this.pin.equals(inputPin); }
    public void setPin(String newPin) { this.pin = newPin; }
}
