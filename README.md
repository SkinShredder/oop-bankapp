# 🏦 OOP BankApp — SkinShredder Bank

A terminal-based banking application built in Java as an Object-Oriented Programming learning project.

## Project Overview

SkinShredder Bank is a console application that simulates a banking system. It features customer registration, account management, deposits, withdrawals, transfers between accounts, and full transaction history — all built with clean OOP principles.

## Features

- **Customer Management:** Register new customers with ID and password authentication (max 3 login attempts)
- **Account Types:** Savings accounts (2% interest) and Checking accounts (configurable overdraft up to 1,000 DKK)
- **Banking Operations:** Deposit, withdraw, transfer between accounts (including cross-customer transfers)
- **Transaction History:** Full timestamped log per account
- **Input Validation:** Robust error handling with custom exceptions

## Architecture

```
src/main/java/com/bankapp/
├── Main.java                  ← Console UI (user interaction)
├── models/
│   ├── BankAccount.java       ← Abstract base class for accounts
│   ├── SavingsAccount.java    ← Savings account (interest rate)
│   ├── CheckingAccount.java   ← Checking account (overdraft)
│   ├── Customer.java          ← Customer with accounts and auth
│   └── Transaction.java       ← Transaction record
├── services/
│   └── BankService.java       ← Business logic layer
└── exceptions/
    └── InsufficientFundsException.java  ← Custom exception
```

## OOP Principles Used

- **Inheritance:** `SavingsAccount` and `CheckingAccount` extend abstract `BankAccount`
- **Encapsulation:** Private fields with getters/setters, password hashing
- **Polymorphism:** Account types override withdrawal logic
- **Abstraction:** Abstract `BankAccount` class defines the contract
- **Single Responsibility:** UI (Main), logic (BankService), data (models) are separated

## How to Run

```bash
# Compile
javac -d bin src/main/java/com/bankapp/**/*.java src/main/java/com/bankapp/*.java

# Run
java -cp bin com.bankapp.Main
```

## Technologies

- **Language:** Java
- **Architecture:** Layered (UI → Service → Models)
- **IDE:** Visual Studio Code

## Author

Sebastian Larsen (SkinShredder) — AI Student @ SDU Odense
