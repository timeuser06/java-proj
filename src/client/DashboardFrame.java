package client;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class DashboardFrame extends JFrame {
    private DefaultTableModel tableModel;
    private JTable table; // Need reference to table to get selected row
    private JProgressBar progressBar;
    private double currentCals = 0;
    private double maxGoal;

    private JComboBox<String> foodDropdown;
    private JTextField txtGrams = new JTextField(5);
    private Map<String, Double> foodDatabase = new HashMap<>();

    public DashboardFrame(String username, double goal) {
        this.maxGoal = goal;
        setTitle("FitNet - " + username);
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);
        // 1. Top Panel
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        progressBar = new JProgressBar(0, (int)maxGoal);
        progressBar.setStringPainted(true);
        topPanel.add(new JLabel(String.format("Daily Goal: %.1f kcal", maxGoal), SwingConstants.CENTER));
        topPanel.add(progressBar);
        add(topPanel, BorderLayout.NORTH);

        // 2. Center Table (Added 'ID' column)
        String[] cols = {"ID", "Food", "Grams", "Calories"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Prevent editing table directly
            }
        };
        table = new JTable(tableModel);
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // 3. Bottom Panel
        JPanel bottomPanel = new JPanel(new GridLayout(2, 1));

        // Input Row
        JPanel inputPanel = new JPanel();
        foodDropdown = new JComboBox<>();
        loadFoodData();

        JButton btnAdd = new JButton("Add Log");
        JButton btnDelete = new JButton("Delete Selected"); // NEW BUTTON
        btnDelete.setForeground(Color.RED);

        inputPanel.add(new JLabel("Food:")); inputPanel.add(foodDropdown);
        inputPanel.add(new JLabel("Grams:")); inputPanel.add(txtGrams);
        inputPanel.add(btnAdd);
        inputPanel.add(btnDelete);

        // Action Row
        JPanel actionPanel = new JPanel();
        JButton btnNextDay = new JButton("End Day / Next Day");
        JButton btnHistory = new JButton("View History");
        actionPanel.add(btnNextDay);
        actionPanel.add(btnHistory);

        bottomPanel.add(inputPanel);
        bottomPanel.add(actionPanel);
        add(bottomPanel, BorderLayout.SOUTH);

        // --- EVENTS ---

        // A. Add Log
        btnAdd.addActionListener(e -> {
            String selectedFood = (String) foodDropdown.getSelectedItem();
            String gramsText = txtGrams.getText();
            try {
                double grams = Double.parseDouble(gramsText);
                if (grams > 0 && selectedFood != null) {
                    double calsPer100 = foodDatabase.getOrDefault(selectedFood, 0.0);
                    double totalCals = (grams / 100.0) * calsPer100;
                    totalCals = Math.round(totalCals * 10.0) / 10.0;

                    String resp = ClientSocket.getInstance().sendRequest("ADD_FOOD|" + selectedFood + "|" + grams + "|" + totalCals);
                    if (resp.equals("ADDED")) {
                        refreshData();
                        txtGrams.setText("");
                    }
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid grams.");
            }
        });

        // B. Delete Log (NEW FEATURE)
        btnDelete.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow != -1) {
                // Get the ID from column 0
                String idToDelete = (String) tableModel.getValueAt(selectedRow, 0);

                String resp = ClientSocket.getInstance().sendRequest("DELETE_LOG|" + idToDelete);
                if (resp.equals("DELETED")) {
                    refreshData(); // Refresh to remove it from screen and recalculate math
                } else {
                    JOptionPane.showMessageDialog(this, "Delete failed.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a row to delete.");
            }
        });

        // C. Next Day
        btnNextDay.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "End today? This saves to history.", "Next Day", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                ClientSocket.getInstance().sendRequest("END_DAY");
                refreshData();
            }
        });

        // D. History
        btnHistory.addActionListener(e -> new HistoryFrame());

        refreshData();
        setVisible(true);
    }

    private void loadFoodData() {
        String response = ClientSocket.getInstance().sendRequest("GET_FOODS");
        if (response.startsWith("FOODS|")) {
            String raw = response.substring(6);
            if (!raw.isEmpty()) {
                String[] items = raw.split(";");
                for (String item : items) {
                    String[] parts = item.split(":");
                    foodDatabase.put(parts[0], Double.parseDouble(parts[1]));
                    foodDropdown.addItem(parts[0]);
                }
            }
        }
    }

    private void refreshData() {
        tableModel.setRowCount(0);
        currentCals = 0;
        String response = ClientSocket.getInstance().sendRequest("GET_LOGS");
        if (response.startsWith("LOGS|") && response.length() > 5) {
            String rawData = response.substring(5);
            if (!rawData.isEmpty()) {
                String[] rows = rawData.split(";");
                for (String row : rows) {
                    // Cols: ID, Name, Grams, Cals
                    String[] cols = row.split(",");
                    tableModel.addRow(cols);
                    // Add to total (index 3 is calories)
                    currentCals += Double.parseDouble(cols[3]);
                }
            }
        }
        progressBar.setValue((int)currentCals);
        progressBar.setString(String.format("%.1f / %.1f kcal", currentCals, maxGoal));
    }
}