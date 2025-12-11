package server_db;

import model.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DataAccessObject {

    public DataAccessObject() {
        // Smartly populate DB if empty
        initFoods();
    }

    private void initFoods() {
        String countSql = "SELECT COUNT(*) FROM food_items";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(countSql)) {

            if (rs.next() && rs.getInt(1) == 0) {
                System.out.println("Populating Food Database...");
                String insertSql = "INSERT INTO food_items (name, calories_per_100g) VALUES (?, ?)";
                try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                    conn.setAutoCommit(false); // Speed up bulk insert

                    // Helper to add batch
                    addBatch(pstmt, "Apple", 52.0);
                    addBatch(pstmt, "Banana", 89.0);
                    addBatch(pstmt, "Orange", 47.0);
                    addBatch(pstmt, "Grapes", 69.0);
                    addBatch(pstmt, "Strawberries", 32.0);
                    addBatch(pstmt, "Blueberries", 57.0);
                    addBatch(pstmt, "Watermelon", 30.0);
                    addBatch(pstmt, "Pineapple", 50.0);
                    addBatch(pstmt, "Mango", 60.0);
                    addBatch(pstmt, "Kiwi", 61.0);
                    addBatch(pstmt, "Peach", 39.0);
                    addBatch(pstmt, "Pear", 57.0);
                    addBatch(pstmt, "Lemon", 29.0);
                    addBatch(pstmt, "Avocado", 160.0);
                    // Vegetables
                    addBatch(pstmt, "Carrot", 41.0);
                    addBatch(pstmt, "Potato", 77.0);
                    addBatch(pstmt, "Sweet Potato", 86.0);
                    addBatch(pstmt, "Tomato", 18.0);
                    addBatch(pstmt, "Cucumber", 15.0);
                    addBatch(pstmt, "Lettuce", 15.0);
                    addBatch(pstmt, "Spinach", 23.0);
                    addBatch(pstmt, "Broccoli", 34.0);
                    addBatch(pstmt, "Onion", 40.0);
                    addBatch(pstmt, "Bell Pepper", 31.0);
                    // Dairy / Meat / Etc
                    addBatch(pstmt, "Milk (Whole)", 61.0);
                    addBatch(pstmt, "Cheddar Cheese", 402.0);
                    addBatch(pstmt, "Butter", 717.0);
                    addBatch(pstmt, "Chicken Breast", 165.0);
                    addBatch(pstmt, "Beef (Lean)", 250.0);
                    addBatch(pstmt, "Salmon", 208.0);
                    addBatch(pstmt, "Eggs", 155.0);
                    addBatch(pstmt, "White Rice", 130.0);
                    addBatch(pstmt, "Oats", 389.0);
                    addBatch(pstmt, "Bread (White)", 265.0);
                    addBatch(pstmt, "Almonds", 579.0);
                    addBatch(pstmt, "Olive Oil", 884.0);
                    addBatch(pstmt, "Chocolate", 546.0);
                    addBatch(pstmt, "Cola", 42.0);

                    pstmt.executeBatch();
                    conn.commit();
                    conn.setAutoCommit(true);
                    System.out.println("Food Database Populated!");
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void addBatch(PreparedStatement pstmt, String name, double cals) throws SQLException {
        pstmt.setString(1, name);
        pstmt.setDouble(2, cals);
        pstmt.addBatch();
    }

    // --- EXISTING METHODS ---

    public User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return new User(rs.getInt("id"), rs.getString("username"), rs.getDouble("daily_goal"));
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public String register(String username, String password, double goal) {
        String sql = "INSERT INTO users (username, password, daily_goal) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setDouble(3, goal);
            pstmt.executeUpdate();
            return "SUCCESS";
        } catch (SQLException e) {
            return (e.getErrorCode() == 1062) ? "DUPLICATE" : "FAIL";
        }
    }

    public void addFoodLog(int userId, String food, double grams, double cals) {
        String sql = "INSERT INTO food_logs (user_id, food_name, grams, calories, log_date) VALUES (?, ?, ?, ?, CURRENT_DATE())";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, food);
            pstmt.setDouble(3, grams);
            pstmt.setDouble(4, cals);
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public String getTodayLogs(int userId) {
        List<String> logs = new ArrayList<>();
        String sql = "SELECT id, food_name, grams, calories FROM food_logs WHERE user_id = ? AND log_date = CURRENT_DATE()";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                // Format: ID,Name,Grams,Cals
                String entry = rs.getInt("id") + "," +
                        rs.getString("food_name") + "," +
                        String.format("%.1f", rs.getDouble("grams")) + "," +
                        String.format("%.1f", rs.getDouble("calories"));
                logs.add(entry);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return String.join(";", logs);
    }

    public void deleteLog(int logId) {
        String sql = "DELETE FROM food_logs WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, logId);
            pstmt.executeUpdate();
            System.out.println("Deleted log ID: " + logId);
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public String getAllFoods() {
        List<String> foods = new ArrayList<>();
        String sql = "SELECT name, calories_per_100g FROM food_items ORDER BY name";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                foods.add(rs.getString("name") + ":" + rs.getDouble("calories_per_100g"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return String.join(";", foods);
    }

    public void endDay(int userId) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Transaction

            // Calculate Total
            double total = 0;
            String sumSql = "SELECT SUM(calories) FROM food_logs WHERE user_id = ? AND log_date = CURRENT_DATE()";
            try (PreparedStatement pstmt = conn.prepareStatement(sumSql)) {
                pstmt.setInt(1, userId);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) total = rs.getDouble(1);
                total = Math.round(total * 10.0) / 10.0;
            }

            // Save to History
            if (total > 0) {
                String histSql = "INSERT INTO daily_history (user_id, total_calories, summary_date) VALUES (?, ?, CURRENT_DATE())";
                try (PreparedStatement pstmt = conn.prepareStatement(histSql)) {
                    pstmt.setInt(1, userId);
                    pstmt.setDouble(2, total);
                    pstmt.executeUpdate();
                }
            }

            // Clear Today's Logs (Simulating moving to a fresh day)
            String delSql = "DELETE FROM food_logs WHERE user_id = ? AND log_date = CURRENT_DATE()";
            try (PreparedStatement pstmt = conn.prepareStatement(delSql)) {
                pstmt.setInt(1, userId);
                pstmt.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    public String getHistory(int userId) {
        List<String> hist = new ArrayList<>();
        String sql = "SELECT h.summary_date, h.total_calories, " +
                "(CASE WHEN h.total_calories >= u.daily_goal THEN 'Yes' ELSE 'No' END) AS achieved " +
                "FROM daily_history h JOIN users u ON h.user_id = u.id " +
                "WHERE h.user_id = ? ORDER BY h.summary_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                hist.add(rs.getString("summary_date") + "," +
                        String.format("%.1f", rs.getDouble("total_calories")) + "," +
                        rs.getString("achieved"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return String.join(";", hist);
    }
}