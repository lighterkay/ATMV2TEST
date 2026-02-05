package atm_system;

import atm_system.services.ATMEngine;

public class Main {
    public static void main(String[] args) {
        ATMEngine atm = new ATMEngine();
        atm.start();
    }
}