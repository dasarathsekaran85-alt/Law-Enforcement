package ui;

import db.DBConnection;
import util.Utils;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AddRecordFrame extends JFrame {

    private JTextField title, officer, date;
    private JComboBox<String> status;

    public AddRecordFrame() {
        setTitle("Add Record");
        setSize(500, 350);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.LIGHT_BG);
        root.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JLabel t = new JLabel("Add New Case");
        t.setFont(Theme.H1);
        t.setForeground(Theme.TEXT_DARK);
        root.add(t, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4,2,10,10));
        form.setOpaque(false);

        form.add(new JLabel("Case Title"));
        title = new JTextField();
        form.add(title);

        form.add(new JLabel("Officer"));
        officer = new JTextField();
        form.add(officer);

        form.add(new JLabel("Status"));
        status = new JComboBox<>(new String[] {"Pending", "Ongoing", "Solved"});
        form.add(status);

        form.add(new JLabel("Date (YYYY-MM-DD)"));
        date = new JTextField();
        form.add(date);

        root.add(form, BorderLayout.CENTER);

        JButton save = UIUtils.primary("Save");
        save.addActionListener(e -> saveRecord());
        root.add(save, BorderLayout.SOUTH);

        add(root);
    }

    private void saveRecord() {
        String t = title.getText().trim();
        String o = officer.getText().trim();
        String s = (String) status.getSelectedItem();
        String d = date.getText().trim();

        if (!Utils.notEmpty(t, o, d)) {
            Utils.warn("Fill all fields.");
            return;
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO records(case_title, officer, status, date) VALUES (?, ?, ?, ?)")) {

            ps.setString(1, t);
            ps.setString(2, o);
            ps.setString(3, s);
            ps.setDate(4, java.sql.Date.valueOf(d));

            ps.executeUpdate();
            Utils.info("Record added.");
            dispose();

        } catch (Exception ex) {
            Utils.error(ex.getMessage());
        }
    }
}
