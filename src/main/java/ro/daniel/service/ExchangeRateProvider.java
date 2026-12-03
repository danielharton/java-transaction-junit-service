package ro.daniel.service;

public interface ExchangeRateProvider {
    double getRate(String fromCurrency, String toCurrency) throws Exception;
}