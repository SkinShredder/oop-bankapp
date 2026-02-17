package com.bankapp.services;

import com.bankapp.models.BankAccount;
import com.bankapp.models.SavingsAccount;
import com.bankapp.models.CheckingAccount;
import com.bankapp.models.Customer;
import com.bankapp.exceptions.InsufficientFundsException;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles all banking operations: managing customers, accounts, and transfers.
 *
 * @author SkinShredder
 * @version 1.0
 */
public class BankService {

    private List<Customer> customers;
    private int nextAccountNumber;

    public BankService() {
        this.customers = new ArrayList<>();
        this.nextAccountNumber = 1;
    }

    /**
     * Registrerer en ny kunde med ID, navn og password.
     *
     * Python-ækvivalent:
     *   def register_customer(self, customer_id, name, password):
     *       customer = Customer(customer_id, name, password)
     *       self.customers.append(customer)
     *       return customer
     *
     * @param customerId unikt kunde-ID
     * @param name kundens fulde navn
     * @param password kundens valgte adgangskode
     * @return det oprettede Customer-objekt
     */
    public Customer registerCustomer(String customerId, String name, String password) {
        Customer customer = new Customer(customerId, name, password);
        customers.add(customer);
        System.out.println("Customer registered: " + name + " (ID: " + customerId + ")");
        return customer;
    }

    public Customer findCustomer(String customerId) {
        for (Customer customer : customers) {
            if (customer.getCustomerId().equals(customerId)) {
                return customer;
            }
        }
        return null;
    }

    public SavingsAccount createSavingsAccount(Customer customer, double initialBalance,
                                               double interestRate) {
        String accountNumber = "SAV-" + String.format("%03d", nextAccountNumber++);
        SavingsAccount account = new SavingsAccount(accountNumber, customer.getName(),
                initialBalance, interestRate);
        customer.addAccount(account);
        return account;
    }

    public CheckingAccount createCheckingAccount(Customer customer, double initialBalance,
                                                 double overdraftLimit) {
        String accountNumber = "CHK-" + String.format("%03d", nextAccountNumber++);
        CheckingAccount account = new CheckingAccount(accountNumber, customer.getName(),
                initialBalance, overdraftLimit);
        customer.addAccount(account);
        return account;
    }

    public BankAccount findAccount(String accountNumber) {
        for (Customer customer : customers) {
            for (BankAccount account : customer.getAccounts()) {
                if (account.getAccountNumber().equals(accountNumber)) {
                    return account;
                }
            }
        }
        return null;
    }

    /**
     * Finder den kunde der ejer en bestemt konto.
     * Søger gennem alle kunder og deres konti globalt.
     *
     * Python ækvivalent:
     *   def find_customer_by_account(self, account_number):
     *       for customer in self.customers:
     *           for account in customer.accounts:
     *               if account.account_number == account_number:
     *                   return customer
     *       return None
     *
     * @param accountNumber kontonummeret der søges efter
     * @return Customer-objektet der ejer kontoen, eller null
     */
    public Customer findCustomerByAccount(String accountNumber) {
        for (Customer customer : customers) {
            for (BankAccount account : customer.getAccounts()) {
                if (account.getAccountNumber().equals(accountNumber)) {
                    return customer;
                }
            }
        }
        return null;
    }

    public void transfer(String fromAccountNumber, String toAccountNumber,
                         double amount) throws InsufficientFundsException {
        BankAccount from = findAccount(fromAccountNumber);
        BankAccount to = findAccount(toAccountNumber);

        if (from == null) {
            System.out.println("Error: Afsenderkonto " + fromAccountNumber + " ikke fundet.");
            return;
        }
        if (to == null) {
            System.out.println("Error: Modtagerkonto " + toAccountNumber + " ikke fundet.");
            return;
        }

        // Find ejerne af begge konti for at vise navne i bekræftelsen
        Customer fromCustomer = findCustomerByAccount(fromAccountNumber);
        Customer toCustomer = findCustomerByAccount(toAccountNumber);

        from.withdraw(amount);
        to.deposit(amount);

        // Vis detaljeret bekræftelse med kundenavne
        System.out.println("\n--- Overførsel gennemført ---");
        System.out.println("Fra: " + fromCustomer.getName() + " (" + fromAccountNumber + ")");
        System.out.println("Til: " + toCustomer.getName() + " (" + toAccountNumber + ")");
        System.out.println("Beløb: " + String.format("%.2f", amount) + " kr.");
        System.out.println("Ny saldo afsender: " + String.format("%.2f", from.getBalance()) + " kr.");
        System.out.println("Ny saldo modtager: " + String.format("%.2f", to.getBalance()) + " kr.");
        System.out.println("-----------------------------");
    }

    public List<Customer> getCustomers() {
        return customers;
    }
}