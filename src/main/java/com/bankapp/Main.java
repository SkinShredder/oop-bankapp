package com.bankapp;

import com.bankapp.exceptions.InsufficientFundsException;
import com.bankapp.models.BankAccount;
import com.bankapp.models.CheckingAccount;
import com.bankapp.models.Customer;
import com.bankapp.models.SavingsAccount;
import com.bankapp.services.BankService;
import java.util.Scanner;

/**
 * Main class — the console-based user interface for the banking system.
 * Acts as the "receptionist": takes user input, delegates to BankService.
 *
 * FLOW:
 *   1. Velkomstskærm → Ny kunde / Eksisterende kunde / Om banken
 *   2. Når kunde er logget ind → Bankmenu med alle operationer
 *   3. "Log ud" sender brugeren tilbage til velkomstskærmen
 *
 * Python-ækvivalent flow:
 *   while True:
 *       choice = welcome_screen()
 *       if choice == 1: customer = register_new()
 *       elif choice == 2: customer = login()
 *       elif choice == 3: show_about()
 *       if customer: bank_menu(customer)
 *
 * @author SkinShredder
 * @version 2.0
 */
public class Main {

    // ===== FELTER =====
    // 'static' fordi alle metoder i Main er static (krævet af main-metoden)
    // Python-ækvivalent: globale variabler i et script

    private static BankService bank = new BankService();
    // ^ Vores service-lag der håndterer al business logic
    //   Python: bank = BankService()

    private static Scanner scanner = new Scanner(System.in);
    // ^ Scanner læser bruger-input fra konsollen
    //   Python: input() — Java kræver et objekt til dette

    private static int nextCustomerId = 1;
    // ^ Tæller der auto-genererer kunde-ID'er: CUST-001, CUST-002, ...
    //   Python: next_customer_id = 1

    // Bankens max overtræksgrænse hentes fra CheckingAccount.MAX_OVERDRAFT
    // så reglen kun er defineret ÉT sted (Single Source of Truth)
    // Python-ækvivalent: MAX_OVERDRAFT = CheckingAccount.MAX_OVERDRAFT

    // ===== MAIN =====
    /**
     * Programmets indgangspunkt.
     * Kører velkomstskærmen i en uendelig loop, indtil brugeren afslutter.
     *
     * Designmønster: "Application Loop" — en ydre loop (velkomst) der indeholder
     * en indre loop (bankmenu). Brugeren kan logge ud og komme tilbage til velkomst.
     */
    public static void main(String[] args) {

        // Ydre loop: Velkomstskærmen — kører indtil brugeren vælger at afslutte
        // Python-ækvivalent:
        //   while True:
        //       choice = show_welcome()
        //       if choice == "exit": break
        boolean appRunning = true;

        while (appRunning) {
            Customer currentCustomer = showWelcomeScreen();
            // ^ Returnerer et Customer-objekt hvis login/registrering lykkedes,
            //   eller null hvis brugeren vil afslutte appen

            if (currentCustomer == null) {
                // Brugeren valgte at afslutte fra velkomstskærmen
                appRunning = false;
            } else {
                // Brugeren er logget ind — vis bankmenuen
                // Bankmenuen kører sin egen loop indtil brugeren logger ud
                runBankMenu(currentCustomer);
            }
        }

        System.out.println("\nTak for besøget hos SkinShredder Bank! Farvel.");
        scanner.close();
    }

    // =========================================================================
    // VELKOMSTSKÆRM
    // =========================================================================

    /**
     * Viser velkomstskærmen med 3 muligheder.
     * Returnerer en Customer når brugeren er klar til bankmenuen,
     * eller null hvis brugeren vil afslutte.
     *
     * Python-ækvivalent:
     *   def show_welcome_screen():
     *       while True:
     *           print("Velkommen til SkinShredder Bank!")
     *           choice = int(input("Vælg: "))
     *           if choice == 1: return register_customer()
     *           elif choice == 2: return login_customer()
     *           elif choice == 3: show_about()
     *           elif choice == 4: return None
     *
     * @return Customer-objekt eller null (afslutte)
     */
    private static Customer showWelcomeScreen() {

        while (true) {
            System.out.println("\n╔══════════════════════════════════════╗");
            System.out.println("║     Velkommen til SkinShredder Bank  ║");
            System.out.println("╠══════════════════════════════════════╣");
            System.out.println("║  1. Ny kunde                        ║");
            System.out.println("║  2. Eksisterende kunde               ║");
            System.out.println("║  3. Om SkinShredder Bank             ║");
            System.out.println("║  4. Afslut                           ║");
            System.out.println("╚══════════════════════════════════════╝");

            int choice = getIntInput("Vælg: ");

            switch (choice) {
                case 1:
                    // Ny kunde: Registrer og returner kunden direkte
                    return registerNewCustomer();

                case 2:
                    // Eksisterende kunde: Log ind med kunde-ID
                    Customer customer = loginExistingCustomer();
                    if (customer != null) {
                        return customer;
                    }
                    // Hvis login fejlede, forbliv på velkomstskærmen
                    break;

                case 3:
                    // Vis information om banken
                    showAboutBank();
                    break;

                case 4:
                    // Afslut appen — returner null som signal
                    return null;

                default:
                    System.out.println("Ugyldigt valg. Prøv igen.");
            }
        }
    }

    /**
     * Registrerer en ny kunde med navn og password.
     * Kunden skal bekræfte sit password for at undgå tastefejl.
     *
     * Python-ækvivalent:
     *   def register_new_customer():
     *       name = input("Navn: ").strip()
     *       while True:
     *           pw = input("Password: ")
     *           confirm = input("Bekræft: ")
     *           if pw == confirm: break
     *       return bank.register_customer(id, name, pw)
     *
     * @return den nyoprettede Customer
     */
    private static Customer registerNewCustomer() {
        System.out.print("\nIndtast dit fulde navn: ");
        String name = scanner.nextLine().trim();

        while (name.isEmpty()) {
            System.out.print("Navn kan ikke være tomt. Indtast dit fulde navn: ");
            name = scanner.nextLine().trim();
        }

        // Opret password med bekræftelse
        // Loop indtil password og bekræftelse matcher
        String password;
        while (true) {
            password = getStringInput("Vælg en adgangskode: ");
            String confirmPassword = getStringInput("Bekræft adgangskode: ");

            // .equals() sammenligner indholdet af to Strings
            // Python-ækvivalent: if pw == confirm:
            if (password.equals(confirmPassword)) {
                break; // Passwords matcher — fortsæt
            } else {
                System.out.println("✗ Adgangskoderne matcher ikke. Prøv igen.");
            }
        }

        // Auto-generer kunde-ID
        String customerId = "CUST-" + String.format("%03d", nextCustomerId++);
        Customer customer = bank.registerCustomer(customerId, name, password);

        System.out.println("\n✓ Velkommen, " + name + "!");
        System.out.println("  Dit kunde-ID er: " + customerId);
        System.out.println("  (Gem dit ID og adgangskode til næste gang du logger ind)\n");

        return customer;
    }

    /**
     * Logger en eksisterende kunde ind med kunde-ID og password.
     * Giver 3 forsøg på at indtaste korrekt password.
     *
     * Python-ækvivalent:
     *   def login_existing_customer():
     *       customer = bank.find_customer(id)
     *       if not customer: return None
     *       for attempt in range(3):
     *           if customer.verify_password(input("Password: ")):
     *               return customer
     *       return None
     *
     * @return Customer hvis login lykkedes, null hvis fejlet
     */
    private static Customer loginExistingCustomer() {
        String customerId = getStringInput("\nIndtast dit kunde-ID (f.eks. CUST-001): ");
        Customer customer = bank.findCustomer(customerId);

        if (customer == null) {
            System.out.println("✗ Kunde med ID '" + customerId + "' ikke fundet.");
            System.out.println("  Vælg 'Ny kunde' for at oprette en konto.\n");
            return null;
        }

        // Password-verifikation med maks. 3 forsøg
        // Sikkerhedsmæssigt: begrænser brute force forsøg
        int maxAttempts = 3;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            String inputPassword = getStringInput("Adgangskode: ");

            if (customer.verifyPassword(inputPassword)) {
                System.out.println("\n✓ Velkommen tilbage, " + customer.getName() + "!\n");
                return customer;
            } else {
                int remaining = maxAttempts - attempt;
                if (remaining > 0) {
                    System.out.println("✗ Forkert adgangskode. "
                            + remaining + " forsøg tilbage.");
                } else {
                    System.out.println("✗ Forkert adgangskode. Ingen flere forsøg.");
                    System.out.println("  Returnerer til hovedmenuen.\n");
                }
            }
        }
        return null;
    }

    /**
     * Viser information om SkinShredder Bank.
     * Business-information præsenteret professionelt.
     */
    private static void showAboutBank() {
        System.out.println("\n╔══════════════════════════════════════════════════════╗");
        System.out.println("║              Om SkinShredder Bank                    ║");
        System.out.println("╠══════════════════════════════════════════════════════╣");
        System.out.println("║                                                      ║");
        System.out.println("║  SkinShredder Bank er en dansk bank, der opererer    ║");
        System.out.println("║  udelukkende i DKK (danske kroner).                 ║");
        System.out.println("║                                                      ║");
        System.out.println("║  Vi tilbyder følgende kontotyper:                    ║");
        System.out.println("║                                                      ║");
        System.out.println("║  ▸ Opsparingskonto                                  ║");
        System.out.println("║    Fast rentesats på 2,0% p.a.                      ║");
        System.out.println("║    Ideel til langsigtet opsparing.                   ║");
        System.out.println("║                                                      ║");
        System.out.println("║  ▸ Lønkonto (Checking)                              ║");
        System.out.println("║    Overtræk op til maks. 1.000 kr.                  ║");
        System.out.println("║    Til daglige transaktioner og overførsler.         ║");
        System.out.println("║                                                      ║");
        System.out.println("║  Tjenester:                                          ║");
        System.out.println("║    • Indsæt og hæv penge                            ║");
        System.out.println("║    • Overfør mellem konti (også på tværs af kunder)  ║");
        System.out.println("║    • Fuld transaktionshistorik                       ║");
        System.out.println("║                                                      ║");
        System.out.println("╚══════════════════════════════════════════════════════╝\n");
    }

    // =========================================================================
    // BANKMENU (kræver indlogget kunde)
    // =========================================================================

    /**
     * Kører bankmenuen for en indlogget kunde.
     * Looper indtil kunden vælger at logge ud.
     *
     * Designmæssigt: Menuen modtager Customer som parameter i stedet for at
     * bruge en global variabel. Dette følger princippet om "dependency injection"
     * — metoden får det den behøver udefra, hvilket gør den nemmere at teste.
     *
     * Python-ækvivalent:
     *   def run_bank_menu(customer):
     *       while True:
     *           print_menu(customer.name)
     *           choice = int(input("Vælg: "))
     *           if choice == 7: break  # Log ud
     *
     * @param currentCustomer den aktive/indloggede kunde
     */
    private static void runBankMenu(Customer currentCustomer) {
        boolean loggedIn = true;

        while (loggedIn) {
            printBankMenu(currentCustomer);
            int choice = getIntInput("Vælg: ");

            switch (choice) {
                case 1:
                    createAccount(currentCustomer);
                    break;
                case 2:
                    deposit(currentCustomer);
                    break;
                case 3:
                    withdraw(currentCustomer);
                    break;
                case 4:
                    transfer(currentCustomer);
                    break;
                case 5:
                    currentCustomer.printCustomerSummary();
                    break;
                case 6:
                    showTransactionHistory(currentCustomer);
                    break;
                case 7:
                    loggedIn = false;
                    System.out.println("\nDu er nu logget ud.\n");
                    break;
                default:
                    System.out.println("Ugyldigt valg. Prøv igen.");
            }
            System.out.println();
        }
    }

    /**
     * Printer bankmenuen med kundens navn i headeren.
     * Viser hvem der er logget ind, så der ikke er tvivl.
     *
     * @param customer den aktive kunde (bruges til at vise navn)
     */
    private static void printBankMenu(Customer customer) {
        System.out.println("========== BANK MENU ==========");
        System.out.println("  Logget ind som: " + customer.getName()
                + " (" + customer.getCustomerId() + ")");
        System.out.println("================================");
        System.out.println("1. Opret konto");
        System.out.println("2. Indsæt penge");
        System.out.println("3. Hæv penge");
        System.out.println("4. Overfør mellem konti");
        System.out.println("5. Vis kundeoverblik");
        System.out.println("6. Vis transaktionshistorik");
        System.out.println("7. Log ud");
        System.out.println("================================");
    }

    // =========================================================================
    // BANKOPERATIONER
    // =========================================================================

    // ===== 1. OPRET KONTO =====
    /**
     * Opretter en ny konto for den aktive kunde.
     * Ingen grund til at spørge om kunde-ID — vi ved allerede hvem der er logget ind.
     *
     * Business rules:
     *   - Opsparingskonto: fast 2% rente (kunden vælger ikke)
     *   - Lønkonto: max overtræksgrænse 1.000 kr.
     *
     * @param customer den aktive kunde
     */
    private static void createAccount(Customer customer) {
        System.out.println("\nKontotype:");
        System.out.println("1. Opsparingskonto (Savings)");
        System.out.println("2. Lønkonto (Checking)");
        int type = getIntInput("Vælg: ");

        double initialBalance = getDoubleInput("Startsaldo: ");

        if (type == 1) {
            // Fast rentesats — banken bestemmer, ikke kunden
            double interestRate = 0.02;
            SavingsAccount account = bank.createSavingsAccount(customer, initialBalance, interestRate);
            System.out.println("Oprettet: " + account);

        } else if (type == 2) {
            double overdraft = getDoubleInput("Overtræksgrænse (maks. "
                    + String.format("%.0f", CheckingAccount.MAX_OVERDRAFT) + " kr.): ");

            // Giv besked hvis kunden bad om mere end max
            // Selve begrænsningen sker i CheckingAccount-constructoren (god OOP)
            if (overdraft > CheckingAccount.MAX_OVERDRAFT) {
                System.out.println("Overtræksgrænsen er sat til maks. "
                        + String.format("%.0f", CheckingAccount.MAX_OVERDRAFT)
                        + " kr. jf. bankens regler.");
            }

            CheckingAccount account = bank.createCheckingAccount(customer, initialBalance, overdraft);
            System.out.println("Oprettet: " + account);

        } else {
            System.out.println("Ugyldig kontotype.");
        }
    }

    // ===== 2. INDSÆT PENGE =====
    /**
     * Indsætter penge på en af kundens konti.
     * Viser kundens konti først, så de nemt kan se kontonumrene.
     *
     * @param customer den aktive kunde
     */
    private static void deposit(Customer customer) {
        if (customer.getAccounts().isEmpty()) {
            System.out.println("Du har ingen konti endnu. Opret en konto først.");
            return;
        }

        showCustomerAccounts(customer);
        String accountNumber = getStringInput("Kontonummer: ");
        BankAccount account = bank.findAccount(accountNumber);

        if (account == null) {
            System.out.println("Konto ikke fundet.");
            return;
        }

        double amount = getDoubleInput("Beløb at indsætte: ");
        account.deposit(amount);
    }

    // ===== 3. HÆV PENGE =====
    /**
     * Hæver penge fra en af kundens konti.
     *
     * @param customer den aktive kunde
     */
    private static void withdraw(Customer customer) {
        if (customer.getAccounts().isEmpty()) {
            System.out.println("Du har ingen konti endnu. Opret en konto først.");
            return;
        }

        showCustomerAccounts(customer);
        String accountNumber = getStringInput("Kontonummer: ");
        BankAccount account = bank.findAccount(accountNumber);

        if (account == null) {
            System.out.println("Konto ikke fundet.");
            return;
        }

        double amount = getDoubleInput("Beløb at hæve: ");

        try {
            account.withdraw(amount);
        } catch (InsufficientFundsException e) {
            System.out.println("⚠ " + e.getMessage());
            System.out.println("  Saldo: " + e.getCurrentBalance() + " kr.");
        }
    }

    // ===== 4. OVERFØR =====
    /**
     * Overfører penge mellem to konti — kan være på tværs af kunder.
     * Viser kundens konti som hjælp til "fra"-kontonummeret.
     *
     * @param customer den aktive kunde
     */
    private static void transfer(Customer customer) {
        if (customer.getAccounts().isEmpty()) {
            System.out.println("Du har ingen konti endnu. Opret en konto først.");
            return;
        }

        System.out.println("\nDine konti:");
        showCustomerAccounts(customer);

        String fromAccount = getStringInput("Fra kontonummer: ");
        String toAccount = getStringInput("Til kontonummer: ");
        double amount = getDoubleInput("Beløb: ");

        try {
            bank.transfer(fromAccount, toAccount, amount);
        } catch (InsufficientFundsException e) {
            System.out.println("⚠ Overførsel fejlet: " + e.getMessage());
        }
    }

    // ===== 6. VIS TRANSAKTIONSHISTORIK =====
    /**
     * Viser transaktionshistorik for en valgt konto.
     *
     * @param customer den aktive kunde
     */
    private static void showTransactionHistory(Customer customer) {
        if (customer.getAccounts().isEmpty()) {
            System.out.println("Du har ingen konti endnu.");
            return;
        }

        showCustomerAccounts(customer);
        String accountNumber = getStringInput("Kontonummer: ");
        BankAccount account = bank.findAccount(accountNumber);

        if (account == null) {
            System.out.println("Konto ikke fundet.");
            return;
        }

        account.printTransactionHistory();
    }

    // =========================================================================
    // HJÆLPE-METODER
    // =========================================================================

    /**
     * Viser en oversigt over kundens konti med kontonumre og saldi.
     * Bruges som hjælp inden deposit, withdraw, transfer, osv.
     *
     * Python-ækvivalent:
     *   def show_customer_accounts(customer):
     *       for acc in customer.accounts:
     *           print(f"  {acc}")
     *
     * @param customer kunden hvis konti skal vises
     */
    private static void showCustomerAccounts(Customer customer) {
        System.out.println("--- Dine konti ---");
        for (BankAccount account : customer.getAccounts()) {
            System.out.println("  " + account);
        }
        System.out.println("------------------");
    }

    /**
     * Reads a String from the user with a prompt.
     * Keeps asking if input is empty.
     */
    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        // ^ .trim() fjerner mellemrum i starten og slutningen
        //   Python: input("...").strip()

        while (input.isEmpty()) {
            System.out.print("Input kan ikke være tomt. " + prompt);
            input = scanner.nextLine().trim();
        }
        return input;
    }

    /**
     * Reads an int from the user with a prompt.
     * Keeps asking if input is not a valid integer.
     */
    private static int getIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Ugyldigt tal. Prøv igen.");
            }
        }
    }

    /**
     * Reads a double from the user with a prompt.
     * Keeps asking if input is not a valid number.
     */
    private static double getDoubleInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Ugyldigt beløb. Prøv igen.");
            }
        }
    }
}
