package server_db;

import model.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DataAccessObject {

    public DataAccessObject() {}

    public User login(String username, String password) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "select * from users where username = ? and password = ?");
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new User(rs.getInt("id"), rs.getString("username"), rs.getDouble("daily_goal"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public String register(String username, String password, double goal) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement("INSERT INTO users (username, password, daily_goal) VALUES (?, ?, ?)");
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setDouble(3, goal);
            pstmt.executeUpdate();
            return "SUCCESS";
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                return "DUPLICATE";
            }
            return "FAIL";
        }
    }

    public void addFoodLog(int userId, String food, double grams, double cals) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement("INSERT INTO food_logs (user_id, food_name, grams, calories, log_date) VALUES (?, ?, ?, ?, CURRENT_DATE())");
            pstmt.setInt(1, userId);
            pstmt.setString(2, food);
            pstmt.setDouble(3, grams);
            pstmt.setDouble(4, cals);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String getTodayLogs(int userId) {
        List<String> logs = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement("SELECT id, food_name, grams, calories FROM food_logs WHERE user_id = ? AND log_date = CURRENT_DATE()");
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String entry = rs.getInt("id") + "," + rs.getString("food_name") + "," + rs.getDouble("grams") + "," + rs.getDouble("calories");
                logs.add(entry);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return String.join(";", logs);
    }

    public void deleteLog(int logId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement("DELETE FROM food_logs WHERE id = ?");
            pstmt.setInt(1, logId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String getAllFoods() {
        List<String> foods = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT name, calories_per_100g FROM food_items ORDER BY name");
            while (rs.next()) {
                foods.add(rs.getString("name") + ":" + rs.getDouble("calories_per_100g"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return String.join(";", foods);
    }

    public void endDay(int userId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            double total = 0;
            PreparedStatement sumPstmt = conn.prepareStatement("SELECT SUM(calories) FROM food_logs WHERE user_id = ? AND log_date = CURRENT_DATE()");
            sumPstmt.setInt(1, userId);
            ResultSet rs = sumPstmt.executeQuery();
            if (rs.next()) {
                total = rs.getDouble(1);
            }

            if (total > 0) {
                PreparedStatement histPstmt = conn.prepareStatement("INSERT INTO daily_history (user_id, total_calories, summary_date) VALUES (?, ?, CURRENT_DATE())");
                histPstmt.setInt(1, userId);
                histPstmt.setDouble(2, total);
                histPstmt.executeUpdate();
            }

            PreparedStatement delPstmt = conn.prepareStatement("DELETE FROM food_logs WHERE user_id = ? AND log_date = CURRENT_DATE()");
            delPstmt.setInt(1, userId);
            delPstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String getHistory(int userId) {
        List<String> hist = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement pstmt = conn.prepareStatement(
                    "SELECT h.summary_date, h.total_calories, " +
                            "(CASE WHEN h.total_calories >= u.daily_goal THEN 'Yes' ELSE 'No' END) AS achieved " +
                            "FROM daily_history h JOIN users u ON h.user_id = u.id " +
                            "WHERE h.user_id = ? ORDER BY h.summary_date DESC"
            );
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                hist.add(rs.getString("summary_date") + "," + rs.getDouble("total_calories") + "," + rs.getString("achieved"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return String.join(";", hist);
    }
}