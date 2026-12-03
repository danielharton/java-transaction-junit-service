package ro.daniel.service;

import static org.junit.Assert.*;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ro.daniel.model.Transaction;
import ro.daniel.repository.TransactionRepository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;

public class TransactionServiceTest {
    private Connection connection;
    private TransactionRepository repository;
    private TransactionService service;

    @Before
    public void setUp() throws Exception {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        repository = new TransactionRepository(connection);
        repository.initSchema();

        // Stub API pentru teste deterministe, independente de retea
        ExchangeRateProvider stubApi = (from, to) -> {
            if ("EUR".equalsIgnoreCase(from) && "RON".equalsIgnoreCase(to)) {
                return 5.0;
            }
            throw new RuntimeException("Unsupported currency pair");
        };

        service = new TransactionService(stubApi, repository);
    }

    @After
    public void tearDown() throws Exception {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    @Test
    public void testRightValidConversionAndPersistence() throws Exception {
        Transaction result = service.processConversion(100.0, "EUR", "RON");

        assertEquals(500.0, result.getConvertedAmount(), 0.001);
        List<Transaction> saved = repository.findAll();
        assertEquals(1, saved.size());
        assertEquals("EUR", saved.get(0).getFromCurrency());
        assertEquals(500.0, saved.get(0).getConvertedAmount(), 0.001);
    }

    @Test
    public void testBoundaryCommissionAppliedAtThreshold() throws Exception {
        Transaction result = service.processConversion(1000.0, "EUR", "RON");
        // 1000 - 1% (10) = 990 * 5.0 = 4950.0
        assertEquals(4950.0, result.getConvertedAmount(), 0.001);
    }

    @Test
    public void testBoundaryNoCommissionBelowThreshold() throws Exception {
        Transaction result = service.processConversion(999.0, "EUR", "RON");
        // 999 * 5.0 = 4995.0
        assertEquals(4995.0, result.getConvertedAmount(), 0.001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testZeroAmountThrowsException() throws Exception {
        service.processConversion(0.0, "EUR", "RON");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeAmountThrowsException() throws Exception {
        service.processConversion(-50.0, "EUR", "RON");
    }

    @Test(expected = IllegalStateException.class)
    public void testExceedingLimitThrowsException() throws Exception {
        service.processConversion(10000.01, "EUR", "RON");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidCurrencyThrowsException() throws Exception {
        service.processConversion(100.0, "EURO", "RON");
    }

    @Test
    public void testApiFailureDoesNotPersistTransaction() throws Exception {
        try {
            service.processConversion(100.0, "USD", "JPY");
            fail("Expected RuntimeException when API fails");
        } catch (RuntimeException ex) {
            assertTrue(repository.findAll().isEmpty());
        }
    }
}