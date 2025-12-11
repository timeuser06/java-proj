package model;
import java.io.Serializable;
public class User implements Serializable {
    private int id;
    private String username;
    private double dailyGoal;
    public User(int id, String username, double dailyGoal) {
        this.id = id;
        this.username = username;
        this.dailyGoal = dailyGoal;
    }
    public int getId() { return id; }
    public String getUsername() { return username; }
    public double getDailyGoal() { return dailyGoal; }
}