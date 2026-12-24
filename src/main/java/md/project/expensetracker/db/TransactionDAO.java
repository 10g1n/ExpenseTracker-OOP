package md.project.expensetracker.db;

import lombok.extern.slf4j.Slf4j;
import md.project.expensetracker.model.*;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
public class TransactionDAO {
    public void save(Transaction transaction) {
        String query = "INSERT INTO transactions (transaction_id, account_id, amount, " +
                "transaction_type, transaction_category, description, transaction_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = DataBaseConnector.getConnection().prepareStatement(query)) {
            statement.setString(1, transaction.getTransactionId().toString());
            statement.setString(2, transaction.getAccountId().toString());
            statement.setBigDecimal(3, transaction.getAmount());
            statement.setString(4, transaction.getTransactionType().toString());
            statement.setString(5, transaction.getTransactionCategory().toString());
            statement.setString(6, transaction.getDescription());
            statement.setDate(7, Date.valueOf(transaction.getTransactionDate()));

            statement.executeUpdate();
        } catch (SQLException e) {
            log.error("Could not save the transaction: {}", e.getMessage());
        }
    }

    public List<Transaction> findByAccountId(UUID accountId) {
        String query = "SELECT * FROM transactions WHERE account_id = ? ORDER BY transaction_date DESC"; // maybe add LIMIT 10 or other value

        try (PreparedStatement statement = DataBaseConnector.getConnection().prepareStatement(query)){
            statement.setString(1, accountId.toString());

            try (ResultSet rs = statement.executeQuery()) {
                List<Transaction> transactions = new ArrayList<>();

                while (rs.next()) {
                    Transaction newTransaction = Transaction.builder()
                            .transactionId(UUID.fromString(rs.getString("transaction_id")))
                            .accountId(UUID.fromString(rs.getString("account_id")))
                            .transactionCategory(Category.valueOf(rs.getString("transaction_category")))
                            .transactionDate(rs.getDate("transaction_date").toLocalDate())
                            .transactionType(TransactionType.valueOf(rs.getString("transaction_type")))
                            .amount(rs.getBigDecimal("amount"))
                            .description(rs.getString("description"))
                            .build();

                    transactions.add(newTransaction);
                }

                return transactions;
            }
        } catch (SQLException e) {
            log.error("Error trying to get the transactions with the account_id: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    public void deleteById(UUID transactionId) {
        String query = "DELETE FROM transactions WHERE transaction_id = ?";

        try (PreparedStatement statement = DataBaseConnector.getConnection().prepareStatement(query)) {
            statement.setString(1, transactionId.toString());

            statement.executeUpdate();
        } catch (SQLException e) {
            log.error("Could not delete the transaction: {}", e.getMessage());
        }
    }
}
