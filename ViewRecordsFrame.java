package ui;

import db.DBConnection;
import util.Utils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ViewRecordsFrame extends JFrame {

    private JTable table;

    public ViewRecordsFrame() {
        setTitle("View Records");
        setSize(900, 500);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.LIGHT_BG);
        root.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JLabel title = new JLabel("All Case Records");
        title.setFont(Theme.H1);
        title.setForeground(Theme.TEXT_DARK);
        root.add(title, BorderLayout.NORTH);

        table = new JTable();
        table.setRowHeight(28);

        JScrollPane sp = new JScrollPane(table);
        root.add(sp, BorderLayout.CENTER);

        loadRecords();

        add(root);
    }

    private void loadRecords() {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement()) {

            ResultSet rs = st.executeQuery("SELECT * FROM records ORDER BY id DESC");

            DefaultTableModel m = new DefaultTableModel(
                    new Object[]{"ID","Case Title","Officer","Status","Date"}, 0);

            while (rs.next()) {
                m.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("case_title"),
                        rs.getString("officer"),
                        rs.getString("status"),
                        rs.getDate("date")
                });
            }

            table.setModel(m);

        } catch (Exception ex) {
            Utils.error(ex.getMessage());
        }
    }
}
