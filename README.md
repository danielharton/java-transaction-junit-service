# Currency Conversion & Transaction Service

A backend Java console application and service developed as part of the **Java Quest** track in **Digital Nation (Generatia Tech)**. The project demonstrates external REST API consumption, relational database persistence via JDBC, and automated unit/integration testing with JUnit 4.

## What the Project Does

The application converts amounts between currencies using live exchange rates, enforces business validation and commission rules, and persists every completed transaction in a local SQLite database.

### Core Business Rules & Architecture
* **Input Validation (`TransactionService`):** Rejects non-positive amounts (`<= 0`), enforces a maximum single-transaction limit of `10,000`, and validates 3-letter ISO currency codes (e.g., `EUR`, `USD`, `RON`).
* **Tiered Commission (`TransactionService`):** Applies a `1%` commission on conversions of `1,000` units or more; conversions below `1,000` have `0%` commission.
* **Live REST API Client (`FrankfurterApiClient`):** Fetches real-time exchange rates from `api.frankfurter.dev` using Java's native `HttpClient` (with redirect handling) and `org.json`. Decoupled behind the `ExchangeRateProvider` interface to allow deterministic testing without network calls.
* **Database Persistence (`TransactionRepository`):** Automatically initializes the `transactions` table in SQLite and uses parameterized `PreparedStatement` queries to prevent SQL injection when storing and retrieving transaction history.
* **Interactive Console Menu (`Main`):** Provides a CLI menu to perform live currency conversions and inspect persisted transaction history.
* **Automated Test Suite (`TransactionServiceTest`):** Contains 8 JUnit 4 tests running against an isolated in-memory SQLite database (`jdbc:sqlite::memory:`) and a stubbed exchange rate provider. Verifies valid conversions, DB persistence, commission boundary values (`999` vs. `1000`), validation exceptions, and rollback/non-persistence on API errors.

## Project Structure

```text
src/
├── main/java/ro/daniel/
│   ├── Main.java                             # Interactive console entry point
│   ├── model/
│   │   └── Transaction.java                  # Transaction domain model
│   ├── repository/
│   │   └── TransactionRepository.java        # SQLite JDBC persistence layer
│   └── service/
│       ├── ExchangeRateProvider.java         # Exchange rate provider interface
│       ├── FrankfurterApiClient.java         # Live REST API HTTP client
│       └── TransactionService.java           # Business logic, validation & commission rules
└── test/java/ro/daniel/service/
    └── TransactionServiceTest.java           # JUnit 4 unit & integration test suite
```

## System Requirements

* **Java Development Kit (JDK):** Java 21 or higher
* **Build Tool:** Apache Maven 3.8+ (or the bundled Maven runner inside IntelliJ IDEA)
* **Network:** Active internet connection required only when running live conversions in `Main` (unit tests run completely offline)
* **Database:** No external database server installation required (uses embedded `sqlite-jdbc`)

## How to Run

### 1. Running the Automated Tests (JUnit 4)
* **Using Maven CLI:**
  ```bash
  mvn test
  ```
* **Using IntelliJ IDEA:** Right-click on `src/test/java/ro/daniel/service/TransactionServiceTest.java` and select **Run 'TransactionServiceTest'**.

### 2. Running the Console Application (`Main`)
* **Using Maven CLI:**
  ```bash
  mvn compile exec:java -Dexec.mainClass="ro.daniel.Main"
  ```
* **Using IntelliJ IDEA:** Open `src/main/java/ro/daniel/Main.java`, right-click inside the editor, and select **Run 'Main.main()'**.

#### Example Console Session
```text
=== Currency Conversion Service ===
1. Conversie noua (curs live API)
2. Istoric tranzactii (SQLite)
0. Iesire
Alege optiunea: 1
Suma: 232
Din moneda (ex: EUR, USD, RON): eur
In moneda (ex: RON, EUR, USD): ron
Rezultat: 232.00 EUR -> 1240.16 RON (salvat in DB)
```