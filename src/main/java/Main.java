package ro.daniel;

import ro.daniel.model.Transaction;
import ro.daniel.repository.TransactionRepository;
import ro.daniel.service.ExchangeRateProvider;
import ro.daniel.service.FrankfurterApiClient;
import ro.daniel.service.TransactionService;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        String dbUrl = "jdbc:sqlite:transactions.db";

        try (Connection connection = DriverManager.getConnection(dbUrl);
             Scanner scanner = new Scanner(System.in)) {

            TransactionRepository repository = new TransactionRepository(connection);
            repository.initSchema();

            ExchangeRateProvider apiClient = new FrankfurterApiClient();
            TransactionService service = new TransactionService(apiClient, repository);

            boolean running = true;
            while (running) {
                System.out.println("\n=== Currency Conversion Service ===");
                System.out.println("1. Conversie noua (curs live API)");
                System.out.println("2. Istoric tranzactii (SQLite)");
                System.out.println("0. Iesire");
                System.out.print("Alege optiunea: ");

                String option = scanner.nextLine().trim();

                switch (option) {
                    case "1":
                        try {
                            System.out.print("Suma: ");
                            double amount = Double.parseDouble(scanner.nextLine().trim());

                            System.out.print("Din moneda (ex: EUR, USD, RON): ");
                            String from = scanner.nextLine().trim().toUpperCase();

                            System.out.print("In moneda (ex: RON, EUR, USD): ");
                            String to = scanner.nextLine().trim().toUpperCase();

                            Transaction tx = service.processConversion(amount, from, to);
                            System.out.printf("Rezultat: %.2f %s -> %.2f %s (salvat in DB)%n",
                                    tx.getOriginalAmount(), tx.getFromCurrency(),
                                    tx.getConvertedAmount(), tx.getToCurrency());
                        } catch (NumberFormatException e) {
                            System.out.println("Eroare: Introdu o valoare numerica valida pentru suma.");
                        } catch (Exception e) {
                            System.out.println("Eroare: " + e.getMessage());
                        }
                        break;

                    case "2":
                        List<Transaction> transactions = repository.findAll();
                        if (transactions.isEmpty()) {
                            System.out.println("Nu exista tranzactii salvate.");
                        } else {
                            System.out.println("\n--- Istoric Tranzactii ---");
                            for (Transaction t : transactions) {
                                System.out.printf("#%d | %.2f %s -> %.2f %s%n",
                                        t.getId(), t.getOriginalAmount(), t.getFromCurrency(),
                                        t.getConvertedAmount(), t.getToCurrency());
                            }
                        }
                        break;

                    case "0":
                        running = false;
                        System.out.println("Aplicatia s-a inchis.");
                        break;

                    default:
                        System.out.println("Optiune invalida.");
                }
            }
        } catch (Exception e) {
            System.err.println("Eroare la initializarea bazei de date: " + e.getMessage());
        }
    }
}