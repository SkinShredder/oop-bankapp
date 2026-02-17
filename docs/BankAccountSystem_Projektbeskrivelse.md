# Bank Account System — Projektbeskrivelse

## Oversigt

Udvikl et konsol-baseret banksystem i Java der håndterer bankkonti, kunder og transaktioner. Projektet er designet til at træne grundlæggende OOP-principper: encapsulation, inheritance, polymorphism og composition.

---

## Funktionelle krav

### Fase 1: Grundlæggende (Start her)

| # | Krav | Beskrivelse |
|---|------|-------------|
| F1 | Opret konto | Systemet skal kunne oprette en bankkonto med unikt kontonummer, kontohaver-navn og startsaldo |
| F2 | Indsæt penge | En bruger skal kunne indsætte et positivt beløb på en konto (deposit) |
| F3 | Hæv penge | En bruger skal kunne hæve penge, men kun hvis der er tilstrækkelig saldo (withdrawal) |
| F4 | Tjek saldo | En bruger skal kunne se sin aktuelle saldo (balance inquiry) |
| F5 | Vis kontoinformation | Systemet skal kunne vise alle detaljer om en konto (nummer, navn, saldo, type) |

### Fase 2: Udvidet

| # | Krav | Beskrivelse |
|---|------|-------------|
| F6 | SavingsAccount | En opsparingskonto med rente (f.eks. 2% årligt). Rente kan beregnes og tilføjes med en metode |
| F7 | CheckingAccount | En lønkonto der tillader overtræk op til en grænse (f.eks. -500 kr) |
| F8 | Kundesystem | En kunde kan eje flere konti. Systemet skal kunne vise alle konti for en given kunde |
| F9 | Transaktionshistorik | Hver konto gemmer en liste af transaktioner (dato, type, beløb) som kan vises |

### Fase 3: Avanceret (valgfri udvidelse)

| # | Krav | Beskrivelse |
|---|------|-------------|
| F10 | Overførsel | Overfør penge mellem to konti (trækker fra den ene, indsætter på den anden) |
| F11 | Gebyrer | CheckingAccount opkræver et gebyr per transaktion (f.eks. 10 kr) |
| F12 | Konsoloversigt | Et simpelt tekstbaseret menu-system der lader brugeren vælge handlinger |

---

## Ikke-funktionelle krav (OOP-krav)

Disse krav handler om **hvordan** koden skal skrives — ikke hvad den gør.

| # | Princip | Krav |
|---|---------|------|
| N1 | **Encapsulation** | Alle felter (fields) skal være `private`. Adgang sker via `public` getter/setter-metoder |
| N2 | **Inheritance** | `SavingsAccount` og `CheckingAccount` skal **arve** fra en fælles `BankAccount`-klasse |
| N3 | **Polymorphism** | Kode der arbejder med konti skal bruge `BankAccount`-typen, så den virker med alle kontotyper |
| N4 | **Composition** | `Customer` skal **indeholde** en `List<BankAccount>` (has-a relation) |
| N5 | **Validering** | Alle metoder skal tjekke for ugyldigt input (negative beløb, null-værdier) |
| N6 | **Exception handling** | Brug custom exceptions (f.eks. `InsufficientFundsException`) i stedet for blot at printe fejl |
| N7 | **Separation of concerns** | Forretningslogik skal ligge i `services/`-klasser, ikke i `Main.java` |

---

## Klassedesign (UML i tekst)

```
┌──────────────────────────────┐
│        BankAccount           │  ← Base class (abstract)
├──────────────────────────────┤
│ - accountNumber: String      │
│ - accountHolder: String      │
│ - balance: double            │
│ - transactions: List<Txn>    │
├──────────────────────────────┤
│ + deposit(amount): void      │
│ + withdraw(amount): void     │
│ + getBalance(): double       │
│ + getAccountInfo(): String   │
│ + getTransactions(): List    │
└──────────────┬───────────────┘
               │ extends
        ┌──────┴──────┐
        │             │
┌───────┴──────┐ ┌────┴──────────┐
│ SavingsAcct  │ │ CheckingAcct  │
├──────────────┤ ├───────────────┤
│ - rate: double│ │ - overdraft   │
├──────────────┤ ├───────────────┤
│ + addInterest│ │ + withdraw()  │  ← Override: tillader overtræk
└──────────────┘ └───────────────┘

┌──────────────────────────────┐
│          Customer            │
├──────────────────────────────┤
│ - customerId: String         │
│ - name: String               │
│ - accounts: List<BankAccount>│
├──────────────────────────────┤
│ + addAccount(acc): void      │
│ + removeAccount(acc): void   │
│ + getTotalBalance(): double  │
└──────────────────────────────┘

┌──────────────────────────────┐
│        Transaction           │
├──────────────────────────────┤
│ - date: LocalDateTime        │
│ - type: String               │
│ - amount: double             │
│ - description: String        │
├──────────────────────────────┤
│ + toString(): String         │
└──────────────────────────────┘
```

---

## Forventet mappestruktur

```
BankAccountSystem/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── bankapp/
│                   ├── Main.java
│                   ├── models/
│                   │   ├── BankAccount.java
│                   │   ├── SavingsAccount.java
│                   │   ├── CheckingAccount.java
│                   │   ├── Customer.java
│                   │   └── Transaction.java
│                   ├── services/
│                   │   └── BankService.java
│                   └── exceptions/
│                       └── InsufficientFundsException.java
├── bin/
├── lib/
└── docs/
```

---

## Anbefalet rækkefølge at kode i

1. `BankAccount.java` — Base class med deposit, withdraw, getBalance
2. `Main.java` — Test BankAccount med hårdkodede værdier
3. `SavingsAccount.java` — Arv + rente-metode
4. `CheckingAccount.java` — Arv + overtræk-logik
5. `Transaction.java` — Simpel data-klasse
6. Tilføj transaktionshistorik til `BankAccount`
7. `Customer.java` — Kundesystem med liste af konti
8. `InsufficientFundsException.java` — Erstat println-fejl med exceptions
9. `BankService.java` — Flyt forretningslogik ud af Main
10. Byg menu-system i `Main.java`
