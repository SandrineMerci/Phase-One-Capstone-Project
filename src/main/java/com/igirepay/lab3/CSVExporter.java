package com.igirepay.lab3;

import com.igirepay.lab1.Transaction;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class CSVExporter {

    public static void exportToCSV(List<Transaction> transactions, String filepath, String accountNumber) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filepath))) {

            pw.println("Account Number: " + accountNumber);
            pw.println("Export Date: " + java.time.LocalDateTime.now());
            pw.println();

            pw.println("ID,Reference,Type,Amount,Status,Timestamp");

            for (Transaction t : transactions) {
                pw.printf("%d,%s,%s,%.2f,%s,%s%n",
                        t.getId(),
                        t.getReferenceId(),
                        t.getTransactionType(),
                        t.getAmount(),
                        t.getStatus(),
                        t.getCreatedAt());
            }


            pw.println();
            pw.println("Total Transactions: " + transactions.size());

            double total = transactions.stream()
                    .filter(t -> t.getStatus().startsWith("SUCCESS"))
                    .mapToDouble(t -> t.getAmount().doubleValue())
                    .sum();
            pw.printf("Total Successful Amount: $%.2f%n", total);
        }
    }


    public static void exportToCSV(List<Transaction> transactions, String filepath) throws IOException {
        exportToCSV(transactions, filepath, "Unknown");
    }
}