package ro.daniel.repository;

import ro.daniel.model.Transaction;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionRepository {
    private final Connection connection;

    public TransactionRepository(Connection connection) {
        this.connection = connection;
    }

    public void initSchema() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS transactions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "original_amount REAL NOT NULL, " +
                "from_currency TEXT NOT NULL, " +
                "to_currency TEXT NOT NULL, " +
                "converted_amount REAL NOT NULL)";
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        }
    }

    public void save(Transaction tx) throws SQLException {
        String sql = "INSERT INTO transactions(original_amount, from_currency, to_currency, converted_amount) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setDouble(1, tx.getOriginalAmount());
            pstmt.setString(2, tx.getFromCurrency());
            pstmt.setString(3, tx.getToCurrency());
            pstmt.setDouble(4, tx.getConvertedAmount());
            pstmt.executeUpdate();
        }
    }

    public List<Transaction> findAll() throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT id, original_amount, from_currency, to_currency, converted_amount FROM transactions";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Transaction(
                        rs.getInt("id"),
                        rs.getDouble("original_amount"),
                        rs.getString("from_currency"),
                        rs.getString("to_currency"),
                        rs.getDouble("converted_amount")
                ));
            }
        }
        return list;
    }
}