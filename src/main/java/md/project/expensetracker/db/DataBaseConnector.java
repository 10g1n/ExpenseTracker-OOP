package md.project.expensetracker.db;

import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@Slf4j
public class DataBaseConnector {
    private static Connection connection;
    private static final String username = System.getenv("DB_USER");
    private static final String password = System.getenv("DB_PASSWORD");
    private static final String url = System.getenv("DB_URL");

    public static Connection getConnection() {
        if (connection == null) {
            try {
                connection = DriverManager.getConnection(url, username, password);
            } catch (SQLException e) {
                log.error(e.getMessage());
            }
        }

        return connection;
    }
}
