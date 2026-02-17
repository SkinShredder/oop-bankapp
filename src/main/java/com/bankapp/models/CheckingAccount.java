package com.bankapp.models;

import com.bankapp.exceptions.InsufficientFundsException;

/**
 * A checking account that allows overdraft up to a specified limit.
 * Used for everyday transactions like salary, bills and purchases.
 *
 * @author SkinShredder
 * @version 1.0
 */
public class CheckingAccount extends BankAccount {

    // FIELDS

    private final double overdraftLimit;

    /**
     * Bankens maksimale overtræksgrænse.
     * 'static final' = en konstant der tilhører KLASSEN, ikke individuelle objekter.
     * Alle CheckingAccount-objekter deler denne værdi.
     *
     * Python-ækvivalent:
     *   class CheckingAccount:
     *       MAX_OVERDRAFT = 1000.0  # class variable
     */
    public static final double MAX_OVERDRAFT = 1000.0;

    // CONSTRUCTOR

    /**
     * Creates a new checking account with an overdraft limit.
     * Enforces the bank's maximum overdraft policy of 1.000 kr.
     *
     * @param accountNumber  unique account identifier
     * @param accountHolder  name of the account owner
     * @param initialBalance starting balance
     * @param overdraftLimit requested overdraft (capped at MAX_OVERDRAFT)
     */
    public CheckingAccount(String accountNumber, String accountHolder,
                           double initialBalance, double overdraftLimit) {

        super(accountNumber, accountHolder, initialBalance);
        // Håndhæv max overtræk — selv hvis nogen kalder constructor direkte
        // Math.min() returnerer den mindste af to værdier
        // Python-ækvivalent: self.overdraft_limit = min(overdraft_limit, self.MAX_OVERDRAFT)
        this.overdraftLimit = Math.min(overdraftLimit, MAX_OVERDRAFT);
    }

    // OVERRIDE

    /**
     * Withdraws money, allowing overdraft up to the limit.
     * Overrides BankAccount's withdraw to allow negative balance.
     *
     * @param amount the amount to withdraw (must be positive)
     */
    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) {
            System.out.println("Error: Withdrawal amount must be positive.");
            return;
        }
        if (amount > getBalance() + overdraftLimit) {
            throw new InsufficientFundsException(
                    "Exceeds overdraft limit. Available: " + (getBalance() + overdraftLimit) + " kr.",
                    getBalance(), amount);
        }
        setBalance(getBalance() - amount);
        addTransaction(new Transaction("WITHDRAWAL", amount, "Withdrawal from checking account"));
        System.out.println("Withdrew " + amount + " kr. New balance: " + getBalance() + " kr.");
    }

    // ===== GETTER =====

    public double getOverdraftLimit() {
        return overdraftLimit;
    }

    // ===== toString =====

    @Override
    public String toString() {
        return String.format("CHECKING | %s | Overdraft Limit: %.2f kr.",
                getAccountInfo(), overdraftLimit);
    }
}