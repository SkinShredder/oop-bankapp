package com.bankapp.models;

import java.time.LocalDateTime; 

/** 
 * Transaction class - Represents a bank transaction with details such as amount, type, and timestamp.
 * Immutable - once created, transaction details cannot be modified.
 *  @author SkinShredder    
 *  @version 1.0
 */

public class Transaction {

    private final LocalDateTime dateTime;

    private final String type;

    private final double amount;

    private final String description;
    
    // Constructor to initialize all fields of the transaction

/** 
 * Creates a new transaction with the specified details.
 * @param type The type of transaction (e.g., "Deposit", "Withdrawal").
 * @param amount The amount involved in the transaction.
 * @param description A brief description of the transaction.
 */

public Transaction(String type, double amount, String description) {
    this.type = type;
    this.amount = amount;
    this.description = description;
    this.dateTime = LocalDateTime.now();

}

// GETTERS

public LocalDateTime getDateTime() {
    return dateTime;
}

public String getType() {
    return type;
}

public double getAmount() {
    return amount;
}

public String getDescription() {
    return description;
}

// toString

@Override
public String toString() {
    return String.format("[%s] %s: %.2f kr. - %s",
        dateTime.toString(),
        type,
        amount,
        description
    );
}

}
