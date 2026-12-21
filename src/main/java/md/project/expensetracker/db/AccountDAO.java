package md.project.expensetracker.db;

import lombok.extern.slf4j.Slf4j;
import md.project.expensetracker.model.Account;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;

// class used as a Repository to talk with the db, like JpaRepository in SpringBoot
@Slf4j
public class AccountDAO {
    public void save(Account account) {
        String query = "INSERT INTO accounts (account_id, username, email, password, created_at) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = DataBaseConnector.getConnection().prepareStatement(query)) {
            statement.setString(1, account.getAccountId().toString());
            statement.setString(2, account.getUsername());
            statement.setString(3, account.getEmail());
            statement.setString(4, BCrypt.hashpw(account.getPassword(), BCrypt.gensalt()));
            statement.setDate(5, (Date) account.getCreatedAt());

            statement.executeUpdate();
        } catch (SQLException e) {
            log.error(e.getMessage());
        }
    }

    public Account findByUsername(String username) {

    }
}
