package com.bankapp.exceptions;

/**
 * Thrown when a withdrawel or trasnfer exceeds available funds.
 * This is a checked exeption - Code that calls withdraw() must handle it
 * 
 * @author SkinShredder
 * @version 1.0
 */
public class InsufficientFundsException extends Exception {
    
    private double currentBalance;

    private double attemptedAmount;

    /**
    * Creates a new insufficientFundsException
    * 
    * @param message A message describing the error
    * @param currentBalance The current balance of the account
    * @param attemptedAmount The amount that was attempted to withdraw or transfer
     */

    public InsufficientFundsException(String message, double currentBalance, double attemptedAmount) {

        super(message);
        this.currentBalance = currentBalance;
        this.attemptedAmount = attemptedAmount;
    }

    public double getCurrentBalance() {
        return currentBalance;
    }

    public double getAttemptedAmount() {
        return attemptedAmount;
    }

}
