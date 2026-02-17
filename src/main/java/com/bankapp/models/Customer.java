package com.bankapp.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a bank customer who can own multiple accounts.
 * Demonstrates compisition: a Customer "has-a" list of BankAccounts.
 * 
 * @author SkinShredder
 * @version 1.0
 * 
 */

public class Customer {
    // Fields

    private String customerId;

    private String name;

    private String password;
    // ^ Kundens adgangskode — gemt som plain text i denne version.
    //   I en rigtig bank ville man bruge hashing (f.eks. BCrypt)
    //   Python-ækvivalent: self.password = password

    private List<BankAccount> accounts; 

    // Constructor

    /**
     * Opretter en ny kunde med ID, navn og adgangskode.
     *
     * Python-ækvivalent:
     *   def __init__(self, customer_id, name, password):
     *       self.customer_id = customer_id
     *       self.name = name
     *       self.password = password
     *       self.accounts = []
     *
     * @param customerId unikt kunde-ID (f.eks. CUST-001)
     * @param name kundens fulde navn
     * @param password kundens valgte adgangskode
     */
    public Customer(String customerId, String name, String password) {
        this.customerId = customerId;
        this.name = name;
        this.password = password;
        this.accounts = new ArrayList<>();
  }
    

    // Methods

    /**
     * Adds a bank account to the customer's list of accounts.
     * @param account
     */

    public void addAccount(BankAccount account) {
        accounts.add(account);
        System.out.println("Account " + account.getAccountNumber() + " added to customer " + name);
    }

       /**
       * Removes a bank account from this customer's list of accounts.
       * 
       * @param accountNumber The account number of the account to remove.
       */

    public void removeAccount(String accountNumber) {
        for (int i = 0; i < accounts.size(); i++) {
            if (accounts.get(i).getAccountNumber().equals(accountNumber)) {
                accounts.remove(i);
                System.out.println("Account " + accountNumber + " removed ");
                return;
            }
        }
        System.out.println("Account " + accountNumber + " not found ");
    }

        /**     
        * Calculates the total balance across all accounts owned by this customer.
        * 
        *@return The total balance of all accounts.
        */
    public double getTotalBalance() {
        double total = 0;
        for (BankAccount account : accounts) {
            total += account.getBalance();
        }
        return total;
    }

/**
 * Prints a summary of the customer and all their accounts.
 */
    public void printCustomerSummary() {
        System.out.println("========================================");
        System.out.println("Customer: " + name + "(ID: " + customerId + ")");
        System.out.println("Number of Accounts: " + accounts.size());
        System.out.println("----------------------------------------");

        if (accounts.isEmpty()) {
            System.out.println("No accounts found for this customer.");
        } else {
            for (BankAccount account : accounts) {
                System.out.println("Account: " + account);
            }
        }

        System.out.println("========================================");
        System.out.println(String.format("Total Balance: %.2f kr.", getTotalBalance()));
        System.out.println("========================================");
    }

    // ===== AUTENTIFICERING =====

    /**
     * Verificerer om det indtastede password matcher kundens password.
     * Returnerer true/false — password'et selv eksponeres aldrig.
     *
     * Python-ækvivalent:
     *   def verify_password(self, input_password):
     *       return self.password == input_password
     *
     * @param inputPassword det password brugeren har indtastet
     * @return true hvis korrekt, false hvis forkert
     */
    public boolean verifyPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    // ===== GETTERS =====

    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public List<BankAccount> getAccounts() {
        return accounts;
    }

    // Bemærk: Ingen getPassword() getter!
    // Vi eksponerer ALDRIG password direkte — kun verifyPassword().
    // Dette er et vigtigt sikkerhedsprincip: "information hiding" / encapsulation.
    // Python ville typisk bruge: @property med kun verify-metode
}