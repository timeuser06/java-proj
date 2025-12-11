package server_db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/fitnet_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";

    // *** CRITICAL: CHANGE THIS TO YOUR ACTUAL MYSQL PASSWORD ***
    private static final String PASS = "4444";

    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() throws SQLException {
        try {
            this.connection = DriverManager.getConnection(URL, USER, PASS);
            System.out.println("DB_DEBUG: Connection established successfully.");
        } catch (SQLException e) {
            System.err.println("DB_DEBUG: CONNECTION FAILED! Check password/DB name.");
            throw e;
        }
    }

    public static Connection getConnection() throws SQLException {
        if (instance == null || instance.connection == null || instance.connection.isClosed()) {
            instance = new DatabaseConnection();
        }
        return instance.connection;
    }
}