package ro.daniel.model;

public class Transaction {
    private int id;
    private double originalAmount;
    private String fromCurrency;
    private String toCurrency;
    private double convertedAmount;

    public Transaction(double originalAmount, String fromCurrency, String toCurrency, double convertedAmount) {
        this.originalAmount = originalAmount;
        this.fromCurrency = fromCurrency;
        this.toCurrency = toCurrency;
        this.convertedAmount = convertedAmount;
    }

    public Transaction(int id, double originalAmount, String fromCurrency, String toCurrency, double convertedAmount) {
        this(originalAmount, fromCurrency, toCurrency, convertedAmount);
        this.id = id;
    }

    public int getId() { return id; }
    public double getOriginalAmount() { return originalAmount; }
    public String getFromCurrency() { return fromCurrency; }
    public String getToCurrency() { return toCurrency; }
    public double getConvertedAmount() { return convertedAmount; }
}