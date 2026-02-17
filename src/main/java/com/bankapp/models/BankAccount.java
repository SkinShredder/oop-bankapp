package com.bankapp.models;

import com.bankapp.exceptions.InsufficientFundsException;
import java.util.ArrayList;
import java.util.List;

/**
 * BankAccount class - Abstract base class for all bank accounts.
 * Cannot be instantiated directly, serves as a blueprint for specific account
 * types - Use saving accounts, checking accounts, etc.
 *
 * @author SkinShredder
 * @version 1.0
 */
public abstract class BankAccount {

    // Common properties for all bank accounts
    private String accountNumber;
    private String accountHolder;
    private double balance;
    private List<Transaction> transactions;

    // Constructor
    /**
     * Creates a new bank account
     *
     * @param accountNumber The unique account number.
     * @param accountHolder The name of the account holder.
     * @param initialBalance starting balance (must be >= 0).
     */
    public BankAccount(String accountNumber, String accountHolder, double initialBalance) {
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        this.balance = initialBalance;
        this.transactions = new ArrayList<>();
    }

    // Methods

    /**
     * Deposits a specified amount into the account.
     *
     * @param amount The amount to deposit (must be > 0).
     */
    public void deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Error: Deposit amount must be positive.");
            return;
        }
        balance += amount;
        transactions.add(new Transaction("DEPOSIT", amount, "Deposit to account"));
        System.out.println("Deposited " + amount + " kr. New balance: " + balance + " kr.");
    }

    /**
     * Withdraws a specified amount from the account.
     * @param amount The amount to withdraw (must be > 0 and <= balance).
     * @throws InsufficientFundsException if the withdrawal amount exceeds the current balance.
     */
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) {
            System.out.println("Error: Withdrawal amount must be positive.");
            return;
        }
        if (amount > balance) {
            throw new InsufficientFundsException(
                    "Insufficient funds. Tried to withdraw " + amount + " kr.",
                    balance, amount);
        }
        balance -= amount;
        transactions.add(new Transaction("WITHDRAWAL", amount, "Withdrawal from account"));
        System.out.println("Withdrew " + amount + " kr. New balance: " + balance + " kr.");
    }

    /**
     * Returns a summary of account
     */
    public String getAccountInfo() {
        return String.format("Account: %s | Holder: %s | Balance: %.2f kr.",
                accountNumber,
                accountHolder,
                balance
        );
    }

    /**
     * Prints all transactions for the account
     */
    public void printTransactionHistory() {
        System.out.println("---Transaction history for account " + accountNumber + "---");
        if (transactions.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        for (Transaction t : transactions) {
            System.out.println(t);
        }
    }

    // GETTERS
    public String getAccountNumber() {
        return accountNumber;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public double getBalance() {
        return balance;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    // PROTECTED HELPER
    /**
     * Allows subclasses to modify balance directly
     * Used by CheckingAccount for overdraft logic.
     */
    protected void setBalance(double newBalance) {
        this.balance = newBalance;
    }

    /**
     * Allows subclasses to add transactions directly
     */
    protected void addTransaction(Transaction transaction) {
        this.transactions.add(transaction);
    }
}