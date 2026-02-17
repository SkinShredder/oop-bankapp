# OOP Instruktionsmanual — Hvordan man går fra opgave til kode

Denne guide beskriver den generelle metode til at angribe et OOP-projekt. Brug den som en tjekliste hver gang du starter et nyt projekt.

---

## Trin 1: Læs opgaven og find substantiver → Klasser

Det allerførste du gør er at læse opgavebeskrivelsen grundigt og **understrege alle substantiver** (navneord). Substantiver er kandidater til at blive klasser.

**Eksempel fra vores opgave:**
> "Udvikl et system til at håndtere **bankkonti**, **kunder** og **transaktioner**. En **kunde** kan eje flere **konti**. Der findes **opsparingskonti** og **lønkonti**."

Substantiver fundet:

| Substantiv | Bliver til | Hvorfor |
|-----------|------------|---------|
| Bankkonto | `BankAccount` klasse | Har data (saldo, nummer) og opførsel (indsæt, hæv) |
| Kunde | `Customer` klasse | Har data (navn, id) og opførsel (tilføj konto) |
| Transaktion | `Transaction` klasse | Har data (beløb, dato, type) |
| Opsparingskonto | `SavingsAccount` klasse | Specialisering af bankkonto |
| Lønkonto | `CheckingAccount` klasse | Specialisering af bankkonto |
| Saldo | `balance` felt (ikke klasse) | Simpel værdi, ikke et objekt med opførsel |
| Kontonummer | `accountNumber` felt | Simpel værdi |

**Tommelfingerregel:** Hvis noget har **både data og opførsel**, er det en klasse. Hvis det bare er en simpel værdi (et tal, en tekst), er det et felt.

---

## Trin 2: Find verber → Metoder

Læs opgaven igen og **understreg alle verber** (udsagnsord). Verber er kandidater til at blive metoder.

> "En bruger skal kunne **indsætte** penge, **hæve** penge, **tjekke** saldo og **overføre** mellem konti."

| Verb | Bliver til | Hører til klasse |
|------|------------|------------------|
| Indsætte | `deposit(amount)` | `BankAccount` |
| Hæve | `withdraw(amount)` | `BankAccount` |
| Tjekke saldo | `getBalance()` | `BankAccount` |
| Overføre | `transfer(from, to, amount)` | `BankService` |
| Oprette konto | `addAccount(account)` | `Customer` |

**Tommelfingerregel:** Spørg dig selv "hvem udfører denne handling?" — svaret er den klasse metoden tilhører.

---

## Trin 3: Find relationer mellem klasser

Der er to grundlæggende relationer i OOP:

### "Is-A" → Inheritance (arv)

Spørg: "Er X en slags Y?"

```
SavingsAccount IS-A BankAccount?  → JA → SavingsAccount extends BankAccount
CheckingAccount IS-A BankAccount? → JA → CheckingAccount extends BankAccount
Customer IS-A BankAccount?        → NEJ → Ingen arv her
```

### "Has-A" → Composition (sammensætning)

Spørg: "Har X en/flere Y?"

```
Customer HAS-A BankAccount?       → JA (flere!) → Customer har List<BankAccount>
BankAccount HAS-A Transaction?    → JA (flere!) → BankAccount har List<Transaction>
BankAccount HAS-A Customer?       → NEJ         → Kontoen "tilhører" en kunde, men kunden ejer kontoen
```

---

## Trin 4: Design klasserne — felter og metoder

For hver klasse, bestem:

1. **Felter (data)**: Hvad skal objektet "huske"? Gør dem `private`.
2. **Konstruktør**: Hvad skal man vide for at oprette objektet?
3. **Metoder (opførsel)**: Hvad kan objektet "gøre"? Gør dem `public`.

**Designprincip — spørg dig selv for hvert felt:**
- Skal andre klasser kunne **læse** det? → Lav en getter
- Skal andre klasser kunne **ændre** det? → Lav en setter (kun hvis nødvendigt!)
- Skal det **beskyttes**? → Hold det private uden setter

Eksempel:
```
BankAccount:
  Felter:   accountNumber (læs, IKKE ændr), balance (læs, ændr kun via deposit/withdraw)
  Metoder:  deposit(), withdraw(), getBalance(), getAccountInfo()
```

`balance` har ingen setter — den eneste måde at ændre den på er via `deposit()` og `withdraw()`. Det er **encapsulation**: du beskytter dataen ved at kontrollere adgangen.

---

## Trin 5: Bestem mappestruktur

Organisér klasser efter **ansvar**, ikke efter type:

| Mappe | Ansvar | Indhold |
|-------|--------|---------|
| `models/` | Hvad er ting? | Dataklasser: BankAccount, Customer, Transaction |
| `services/` | Hvad kan vi gøre? | Forretningslogik: BankService |
| `exceptions/` | Hvad kan gå galt? | Custom exceptions: InsufficientFundsException |

Undgå at smide alt i én mappe. Selv med et lille projekt træner du dig i at tænke i ansvarsområder.

---

## Trin 6: Implementér bottom-up

Start med de simpleste klasser og byg opad:

```
Niveau 1 (ingen afhængigheder):
  Transaction.java         ← Simpel dataklasse, afhænger af intet

Niveau 2 (afhænger af niveau 1):
  BankAccount.java         ← Bruger Transaction
  
Niveau 3 (afhænger af niveau 2):
  SavingsAccount.java      ← Arver fra BankAccount
  CheckingAccount.java     ← Arver fra BankAccount
  Customer.java            ← Bruger BankAccount

Niveau 4 (afhænger af niveau 3):
  BankService.java         ← Bruger Customer + konti
  
Niveau 5 (toppen):
  Main.java                ← Binder alt sammen
```

**Hvorfor bottom-up?** Fordi du kan teste hver klasse isoleret. Når du laver `SavingsAccount`, ved du allerede at `BankAccount` virker.

**Undtagelse:** Start gerne med en minimal `Main.java` med et par hårdkodede test-linjer, så du kan køre programmet undervejs.

---

## Trin 7: Test løbende

For **hver** klasse du laver:

1. Opret et objekt i `Main.java`
2. Kald dets metoder
3. Print resultaterne
4. Tjek at output giver mening

```java
// I Main.java — midlertidig testkode
BankAccount acc = new SavingsAccount("001", "Seb", 1000.0, 0.02);
acc.deposit(500);
acc.withdraw(200);
System.out.println(acc.getAccountInfo());  // Forventet: saldo = 1300
```

Slet ikke testkoden med det samme — flyt den eventuelt til en kommentar eller en separat testfil.

---

## Trin 8: Refaktorér

Når alt virker, kig på koden med friske øjne:

- **Er der duplikeret kode?** → Flyt den til en fælles metode eller base class
- **Er Main.java for lang?** → Flyt logik til en service-klasse
- **Er der public felter?** → Gør dem private + tilføj getters
- **Fanger du fejl med if-statements?** → Overvej at bruge exceptions i stedet

---

## Tjekliste (print denne og brug den)

```
[ ] 1. Læst opgaven, fundet substantiver → klasser
[ ] 2. Fundet verber → metoder
[ ] 3. Bestemt relationer (is-a / has-a)
[ ] 4. Designet felter og metoder for hver klasse
[ ] 5. Oprettet mappestruktur
[ ] 6. Implementeret bottom-up, testet løbende
[ ] 7. Refaktoreret: ingen duplikering, korrekt encapsulation
```
