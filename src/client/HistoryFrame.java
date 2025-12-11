package client;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class HistoryFrame extends JFrame {
    public HistoryFrame() {
        setTitle("My History");
        setSize(400, 300);
        setLocationRelativeTo(null);

        String[] cols = {"Date", "Total Calories", "Goal Achieved"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = new JTable(model);
        add(new JScrollPane(table));

        // Load Data
        String response = ClientSocket.getInstance().sendRequest("GET_HISTORY");
        if (response.startsWith("HISTORY|") && response.length() > 8) {
            String raw = response.substring(8);
            if (!raw.isEmpty()) {
                String[] rows = raw.split(";");
                for (String row : rows) {
                    model.addRow(row.split(","));
                }
            }
        }

        setVisible(true);
    }
}