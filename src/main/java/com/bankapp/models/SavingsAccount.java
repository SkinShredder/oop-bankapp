package com.bankapp.models;

/** 
 * SavingsAccount class - earns interest on its balance over time.
 * Inherits functionality from BankAccount
 *  @author SkinShredder
 *  @version 1.0        
 */

public class SavingsAccount extends BankAccount {
    
// FIELDS

private double interestRate;

// CONSTRUCTOR

/**
 * Creates a new savings account with an interest rate.
 * @param accountNumber The unique account number.
 * @param accountHolder The name of the account holder.
 * @param initialBalance starting balance (must be >= 0).
 * @param interestRate The interest rate for the savings account (e.g., 0.05 for 5%).
 */
public SavingsAccount(String accountNumber, String accountHolder, double initialBalance, double interestRate) {
    super(accountNumber, accountHolder, initialBalance);
    this.interestRate = interestRate;
}

// METHODS

/**
 * Calculates and adds interest to the account balance based on the current balance and interest rate.
 *Interest = current balance * interest rate
 */

public void applyInterest() {
    double interest = getBalance() * interestRate;
    deposit(interest); // Use the deposit method to add interest to the balance and create a transaction
}

// GETTERS

@Override
public String toString() {
    return String.format("SAVINGS | %s | Interest Rate: %.1f%%",
        getAccountInfo(), interestRate * 100);
}


}
