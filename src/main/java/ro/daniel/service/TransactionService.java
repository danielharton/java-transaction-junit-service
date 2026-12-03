package ro.daniel.service;

import ro.daniel.model.Transaction;
import ro.daniel.repository.TransactionRepository;

public class TransactionService {
    private static final double MAX_TRANSACTION_LIMIT = 10000.0;
    private static final double COMMISSION_THRESHOLD = 1000.0;
    private static final double COMMISSION_RATE = 0.01;

    private final ExchangeRateProvider rateProvider;
    private final TransactionRepository repository;

    public TransactionService(ExchangeRateProvider rateProvider, TransactionRepository repository) {
        this.rateProvider = rateProvider;
        this.repository = repository;
    }

    public Transaction processConversion(double amount, String fromCurrency, String toCurrency) throws Exception {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be strictly positive");
        }
        if (amount > MAX_TRANSACTION_LIMIT) {
            throw new IllegalStateException("Amount exceeds single transaction limit");
        }
        if (fromCurrency == null || toCurrency == null || fromCurrency.length() != 3 || toCurrency.length() != 3) {
            throw new IllegalArgumentException("Currency codes must be 3-letter ISO strings");
        }

        double netAmount = amount;
        if (amount >= COMMISSION_THRESHOLD) {
            netAmount = amount * (1.0 - COMMISSION_RATE);
        }

        double rate = rateProvider.getRate(fromCurrency, toCurrency);
        if (rate <= 0) {
            throw new IllegalStateException("Invalid exchange rate received from API");
        }

        double convertedAmount = Math.round(netAmount * rate * 100.0) / 100.0;
        Transaction tx = new Transaction(amount, fromCurrency.toUpperCase(), toCurrency.toUpperCase(), convertedAmount);
        repository.save(tx);
        return tx;
    }
}