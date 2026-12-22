package md.project.expensetracker.db;

import lombok.extern.slf4j.Slf4j;
import md.project.expensetracker.model.Account;
import md.project.expensetracker.model.Currency;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

// class used as a Repository to talk with the db, like JpaRepository in SpringBoot
@Slf4j
public class AccountDAO {
    public void save(Account account) {
        String query = "INSERT INTO accounts (account_id, username, email, password, created_at, currency) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = DataBaseConnector.getConnection().prepareStatement(query)) {
            statement.setString(1, account.getAccountId().toString());
            statement.setString(2, account.getUsername());
            statement.setString(3, account.getEmail());
            statement.setString(4, BCrypt.hashpw(account.getPassword(), BCrypt.gensalt()));
            statement.setDate(5, (Date) account.getCreatedAt());
            statement.setString(6, account.getCurrency().toString());

            statement.executeUpdate();
        } catch (SQLException e) {
            log.error(e.getMessage());
        }
    }

    public Account findByEmail(String email) {
        String query = "SELECT * FROM accounts WHERE email = ?";

        try (PreparedStatement statement = DataBaseConnector.getConnection().prepareStatement(query)) {
            statement.setString(1, email);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Account.builder()
                            .email(email)
                            .accountId(UUID.fromString(rs.getString("account_id")))
                            .password(rs.getString("password"))
                            .username(rs.getString("username"))
                            .createdAt(rs.getDate("created_at"))
                            .currency(Currency.valueOf(rs.getString("currency")))
                            .build();
                }
            }
        } catch (SQLException e) {
            log.error("Error finding account by email: {}", e.getMessage());
        }

        return null;
    }
}
