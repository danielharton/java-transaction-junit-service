package ro.daniel.service;

import org.json.JSONObject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class FrankfurterApiClient implements ExchangeRateProvider {
    private final HttpClient httpClient = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    @Override
    public double getRate(String fromCurrency, String toCurrency) throws Exception {
        if (fromCurrency.equalsIgnoreCase(toCurrency)) {
            return 1.0;
        }
        String url = String.format("https://api.frankfurter.dev/v2/rate/%s/%s",
                fromCurrency.toLowerCase(), toCurrency.toLowerCase());

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new RuntimeException("API error: HTTP " + response.statusCode());
        }

        JSONObject json = new JSONObject(response.body());
        return json.getDouble("rate");
    }
}