package atm_system.hardware;

public class ATMHardware {
    // Levels for the technician (editable)
    private int paperLevel = 45; // Percentage
    private int inkLevel = 12;   // Percentage

    public int getPaperLevel() { return paperLevel; }
    public int getInkLevel() { return inkLevel; }

    public void setPaperLevel(int level) { this.paperLevel = Math.max(0, Math.min(100, level)); }
    public void setInkLevel(int level) { this.inkLevel = Math.max(0, Math.min(100, level)); }

    public void refillPaper() { this.paperLevel = 100; }
    public void refillInk() { this.inkLevel = 100; }

    public void showStatus() {
        System.out.println("\n--- ATM Hardware Status ---");
        System.out.println("Paper Level: " + paperLevel + "%");
        System.out.println("Ink Level: " + inkLevel + "%");
        System.out.println("Maintenance Required: " + (inkLevel < 20 ? "YES (Low Ink)" : "NO"));
    }
}