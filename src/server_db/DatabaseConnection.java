package server_db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static Connection connection;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            String url = "jdbc:mysql://localhost:3306/fitnet_db?useSSL=false&serverTimezone=UTC";
            String user = "root";
            String pass = "4444"; // CHANGE TO YOUR MYSQL PASSWORD
            connection = DriverManager.getConnection(url, user, pass);
        }
        return connection;
    }
}