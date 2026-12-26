package md.project.expensetracker.db;

import lombok.extern.slf4j.Slf4j;
import md.project.expensetracker.exceptions.AuthenticationException;
import md.project.expensetracker.exceptions.UsernameAlreadyTakenException;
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
        if (findByUsername(account.getUsername()) != null) {
            throw new UsernameAlreadyTakenException("Username already taken");
        }

        String query = "INSERT INTO accounts (account_id, username, email, password, created_at, currency) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = DataBaseConnector.getConnection().prepareStatement(query)) {
            statement.setString(1, account.getAccountId().toString());
            statement.setString(2, account.getUsername());
            statement.setString(3, account.getEmail());
            statement.setString(4, BCrypt.hashpw(account.getPassword(), BCrypt.gensalt()));
            statement.setDate(5, Date.valueOf(account.getCreatedAt()));
            statement.setString(6, account.getCurrency().toString());

            statement.executeUpdate();
        } catch (SQLException e) {
            log.error(e.getMessage());
        }
    }

    public Account findByUsername(String username) {
        String query = "SELECT * FROM accounts WHERE username = ?";

        try (PreparedStatement statement = DataBaseConnector.getConnection().prepareStatement(query)) {
            statement.setString(1, username);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Account.builder()
                            .email(rs.getString("email"))
                            .accountId(UUID.fromString(rs.getString("account_id")))
                            .password(rs.getString("password"))
                            .username(username)
                            .createdAt(rs.getDate("created_at").toLocalDate())
                            .currency(Currency.valueOf(rs.getString("currency")))
                            .build();
                }
            }
        } catch (SQLException e) {
            log.error("Error finding account by username: {}", e.getMessage());
        }

        return null;
    }

//    public boolean doesUsernameExist(String username) {
//        String query = "SELECT 1 FROM accounts WHERE username = ? LIMIT 1";
//
//        try (PreparedStatement stmt = DataBaseConnector.getConnection().prepareStatement(query)) {
//            stmt.setString(1, username);
//
//            ResultSet set = stmt.executeQuery();
//
//            return set.next();
//        } catch (SQLException e) {
//            log.error("Error finding account by username: {}", e.getMessage());
//            return false;
//        }
//    }

    public Account authenticate(String username, String password) {
        Account account = findByUsername(username);

        if (account == null || !BCrypt.checkpw(password, account.getPassword())) {
            throw new AuthenticationException("Invalid username or password!");
        }

        return account;
    }
}
