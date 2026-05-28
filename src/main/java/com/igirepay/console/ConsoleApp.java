package com.igirepay.console;

import com.igirepay.lab1.*;
import com.igirepay.lab2.*;
import com.igirepay.lab3.AuthService;
import com.igirepay.lab3.ReportService;
import com.igirepay.lab3.TransactionService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class ConsoleApp {
    private static Scanner scanner = new Scanner(System.in);
    private static CustomerDAO customerDAO = new CustomerDAO();
    private static AccountDAO accountDAO = new AccountDAO();
    private static TransactionDAO transactionDAO = new TransactionDAO();
    private static TransactionService transactionService = new TransactionService();
    private static ReportService reportService = new ReportService();
    private static AuthService authService = new AuthService();
    private static Customer loggedInCustomer = null;

    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║     IGIREPAY DIGITAL WALLET - CONSOLE   ║");
        System.out.println("╚════════════════════════════════════════╝");

        while (true) {
            if (loggedInCustomer == null) {
                showMainMenu();
            } else {
                showCustomerMenu();
            }
        }
    }

    private static void showMainMenu() {
        System.out.println("\n MAIN MENU");
        System.out.println("1. Register New Customer");
        System.out.println("2. Login");
        System.out.println("3. Exit");
        System.out.print("Choose: ");

        int choice = getIntInput();
        switch (choice) {
            case 1: register(); break;
            case 2: login(); break;
            case 3:
                System.out.println("Thank you for using IgirePay!");
                System.exit(0);
                break;
            default: System.out.println(" Invalid choice!");
        }
    }

    private static void showCustomerMenu() {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║   Welcome, " + loggedInCustomer.getFullName() + "!");
        System.out.println("╚════════════════════════════════════════╝");
        System.out.println("\n ACCOUNT MANAGEMENT");
        System.out.println("1. View My Accounts");
        System.out.println("2. Create Wallet Account");
        System.out.println("3. Create Savings Account");
        System.out.println("4. Delete Account");
        System.out.println("\n TRANSACTIONS");
        System.out.println("5. Deposit Money");
        System.out.println("6. Withdraw Money");
        System.out.println("7. Transfer Money");
        System.out.println("8. View Transaction History");
        System.out.println("\n REPORTS");
        System.out.println("9. Export CSV Report");
        System.out.println("10. Daily Transaction Summary");
        System.out.println("\n SECURITY");
        System.out.println("11. Change PIN");
        System.out.println("12. Update My Information");
        System.out.println("13. Logout");
        System.out.print("\nChoose: ");

        int choice = getIntInput();
        try {
            switch (choice) {
                case 1: viewAccounts(); break;
                case 2: createWalletAccount(); break;
                case 3: createSavingsAccount(); break;
                case 4: deleteAccount(); break;
                case 5: deposit(); break;
                case 6: withdraw(); break;
                case 7: transfer(); break;
                case 8: viewHistory(); break;
                case 9: exportCSV(); break;
                case 10: dailySummary(); break;
                case 11: changePin(); break;
                case 12: updateInfo(); break;
                case 13:
                    loggedInCustomer = null;
                    System.out.println(" Logged out successfully!");
                    break;
                default: System.out.println(" Invalid choice!");
            }
        } catch (Exception e) {
            System.out.println(" Error: " + e.getMessage());
        }
    }

    private static void register() {
        try {
            System.out.println("\n CUSTOMER REGISTRATION");
            System.out.print("Full Name: ");
            String name = scanner.nextLine();
            System.out.print("Email: ");
            String email = scanner.nextLine();
            System.out.print("Phone Number: ");
            String phone = scanner.nextLine();
            System.out.print("Create 4-digit PIN: ");
            String pin = scanner.nextLine();

            Customer customer = new Customer(0, name, email, phone, PinHasher.hash(pin), null);
            customerDAO.createCustomer(customer);
            System.out.println(" Registration successful! Please login.");
        } catch (SQLException e) {
            System.out.println(" Registration failed: " + e.getMessage());
        }
    }

    private static void login() {
        try {
            System.out.print("Email: ");
            String email = scanner.nextLine();
            System.out.print("PIN: ");
            String pin = scanner.nextLine();

            int customerId = authService.authenticate(email, pin);
            if (customerId != -1) {
                loggedInCustomer = customerDAO.getCustomerById(customerId);
                System.out.println(" Welcome back, " + loggedInCustomer.getFullName() + "!");
            } else {
                System.out.println(" Invalid email or PIN!");
            }
        } catch (SQLException e) {
            System.out.println(" Login error: " + e.getMessage());
        }
    }

    private static void viewAccounts() throws SQLException {
        List<Account> accounts = accountDAO.getAccountsByCustomer(loggedInCustomer.getId());
        if (accounts.isEmpty()) {
            System.out.println(" No accounts found. Create one first!");
        } else {
            System.out.println("\n YOUR ACCOUNTS:");
            System.out.println("------------------------------------------------");
            for (Account acc : accounts) {
                System.out.printf(" %s | #%s | Balance: $%.2f | Active: %s%n",
                        acc.getClass().getSimpleName(),
                        acc.getAccountNumber(),
                        acc.getBalance(),
                        acc.isActive() ? "Yes" : "No");
            }
            System.out.println("------------------------------------------------");
        }
    }

    private static void createWalletAccount() throws SQLException {
        System.out.print("Initial deposit amount: $");
        BigDecimal amount = new BigDecimal(scanner.nextLine());
        accountDAO.createAccount(loggedInCustomer.getId(), "WALLET", amount);
    }

    private static void createSavingsAccount() throws SQLException {
        System.out.print("Initial deposit amount: $");
        BigDecimal amount = new BigDecimal(scanner.nextLine());
        accountDAO.createAccount(loggedInCustomer.getId(), "SAVINGS", amount);
    }

    private static void deleteAccount() throws SQLException {
        System.out.print("Enter Account Number to delete: ");
        String accountNumber = scanner.nextLine();
        int accountId = accountDAO.getAccountIdByNumber(accountNumber);
        if (accountId == -1) {
            System.out.println("Account not found!");
            return;
        }
        accountDAO.deleteAccount(accountId);
        System.out.println("Account deleted!");
    }

    private static void deposit() throws Exception {
        System.out.print("Account Number: ");
        String accountNumber = scanner.nextLine();
        System.out.print("Amount: $");
        BigDecimal amount = new BigDecimal(scanner.nextLine());

        String referenceId = UUID.randomUUID().toString();
        String result = transactionService.processTransactionByAccountNumber(accountNumber, amount, "DEPOSIT", referenceId);
        System.out.println("Deposit successful! Reference: " + result);
    }

    private static void withdraw() throws Exception {
        System.out.print("Account Number: ");
        String accountNumber = scanner.nextLine();
        System.out.print("Amount: $");
        BigDecimal amount = new BigDecimal(scanner.nextLine());
        String referenceId = UUID.randomUUID().toString();
        String result = transactionService.processTransactionByAccountNumber(accountNumber, amount, "WITHDRAWAL", referenceId);
        System.out.println("Withdrawal successful! Reference: " + result);
    }

    private static void transfer() throws Exception {
        System.out.print("From Account Number: ");
        String fromAccount = scanner.nextLine();
        System.out.print("To Account Number: ");
        String toAccount = scanner.nextLine();
        System.out.print("Amount: $");
        BigDecimal amount = new BigDecimal(scanner.nextLine());

        String referenceId = UUID.randomUUID().toString();
        transactionService.transferByAccountNumber(fromAccount, toAccount, amount, referenceId);
        System.out.println("Transfer successful! Reference: " + referenceId);
    }

    private static void viewHistory() throws SQLException {
        System.out.print(" Account Number: ");
        String accountNumber = scanner.nextLine();

        int accountId = accountDAO.getAccountIdByNumber(accountNumber);
        if (accountId == -1) {
            System.out.println(" Account not found!");
            return;
        }

        List<Transaction> transactions = transactionDAO.getTransactionsByAccount(accountId);
        if (transactions.isEmpty()) {
            System.out.println(" No transactions found.");
        } else {
            System.out.println("\n TRANSACTION HISTORY:");
            System.out.println("------------------------------------------------");
            System.out.printf("%-36s %-12s %-10s %-10s%n", "REFERENCE", "TYPE", "AMOUNT", "DATE");
            System.out.println("------------------------------------------------");
            for (Transaction t : transactions) {
                System.out.printf("%-36s %-12s $%-9.2f %s%n",
                        t.getReferenceId(),
                        t.getTransactionType(),
                        t.getAmount(),
                        t.getCreatedAt().toLocalDate());
            }
            System.out.println("------------------------------------------------");
        }
    }

    private static void exportCSV() throws Exception {
        System.out.print("Account Number for report: ");
        String accountNumber = scanner.nextLine();
        int accountId = accountDAO.getAccountIdByNumber(accountNumber);

        if (accountId == -1) {
            System.out.println("Account not found!");
            return;
        }

        System.out.print("Filename (e.g., statement.csv): ");
        String filename = scanner.nextLine();
        if (!filename.endsWith(".csv")) filename += ".csv";

        reportService.exportAccountHistory(accountId, filename);
        System.out.println("CSV exported to: " + filename);
    }

    private static void dailySummary() throws SQLException {
        System.out.print("Enter date (YYYY-MM-DD): ");
        String dateStr = scanner.nextLine();
        LocalDate date = LocalDate.parse(dateStr);

        String summary = reportService.getDailySummary(date);
        System.out.println("\n " + summary);
    }

    private static void changePin() throws Exception {
        System.out.print("Enter current PIN: ");
        String oldPin = scanner.nextLine();
        System.out.print("Enter new PIN (4 digits): ");
        String newPin = scanner.nextLine();
        System.out.print("Confirm new PIN: ");
        String confirmPin = scanner.nextLine();

        if (!newPin.equals(confirmPin)) {
            System.out.println("PINs don't match!");
            return;
        }

        authService.changePin(loggedInCustomer.getId(), oldPin, newPin);
        System.out.println(" PIN changed successfully!");
    }

    private static void updateInfo() throws SQLException {
        System.out.println("UPDATE YOUR INFORMATION");
        System.out.print("New Full Name (" + loggedInCustomer.getFullName() + "): ");
        String name = scanner.nextLine();
        if (!name.isEmpty()) loggedInCustomer.setFullName(name);

        System.out.print("New Phone (" + loggedInCustomer.getPhoneNumber() + "): ");
        String phone = scanner.nextLine();
        if (!phone.isEmpty()) loggedInCustomer.setPhoneNumber(phone);

        customerDAO.updateCustomer(loggedInCustomer);
        System.out.println(" Information updated!");
    }

    private static int getIntInput() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print(" Please enter a valid number: ");
            }
        }
    }
}