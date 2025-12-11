package client;
import javax.swing.*;
import java.awt.*;
public class LoginFrame extends JFrame {
    private JTextField userField = new JTextField(15);
    private JPasswordField passField = new JPasswordField(15);
    private JButton btnLogin = new JButton("Login");
    private JButton btnRegister = new JButton("Register");
    public LoginFrame() {
        setTitle("FitNet Login");
        setSize(300, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new FlowLayout());
        setLocationRelativeTo(null);
        add(new JLabel("Username:")); add(userField);
        add(new JLabel("Password:")); add(passField);
        add(btnLogin); add(btnRegister);
        btnLogin.addActionListener(e -> performLogin());
        btnRegister.addActionListener(e -> {
            String u = JOptionPane.showInputDialog("New Username:");
            String p = JOptionPane.showInputDialog("New Password:");
            String g = JOptionPane.showInputDialog("Daily Calorie Goal:");
            if (u == null || p == null || g == null) return;  // Cancelled
            try {
                Double.parseDouble(g);
                if (!u.isEmpty() && !p.isEmpty()) {
                    String resp = ClientSocket.getInstance().sendRequest("REGISTER|" + u + "|" + p + "|" + g);
                    if (resp.equals("SUCCESS")) {
                        JOptionPane.showMessageDialog(null, "Registered! Now Login.");
                    } else if (resp.equals("DUPLICATE")) {
                        JOptionPane.showMessageDialog(null, "Username already exists");
                    } else {
                        JOptionPane.showMessageDialog(null, "Registration Failed");
                    }
                } else {
                    JOptionPane.showMessageDialog(null, "Username and password required");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Invalid goal—must be a number");
            }
        });
        setVisible(true);
    }
    private void performLogin() {
        String u = userField.getText();
        String p = new String(passField.getPassword());
        String response = ClientSocket.getInstance().sendRequest("LOGIN|" + u + "|" + p);
        if (response.startsWith("SUCCESS")) {
            double goal = Double.parseDouble(response.split("\\|")[1]);
            new DashboardFrame(u, goal);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(null, "Invalid Credentials");
        }
    }
    public static void main(String[] args) {
        new LoginFrame();
    }
}