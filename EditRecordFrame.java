package ui;

import db.DBConnection;
import util.Utils;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class EditRecordFrame extends JFrame {

    private JTextField id, title, officer, date;
    private JComboBox<String> status;

    public EditRecordFrame() {
        setTitle("Edit Record");
        setSize(520, 380);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.LIGHT_BG);
        root.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JLabel t = new JLabel("Edit Case");
        t.setFont(Theme.H1);
        root.add(t, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8,8,8,8);
        g.fill = GridBagConstraints.HORIZONTAL;

        int y = 0;

        g.gridx=0; g.gridy=y;
        form.add(new JLabel("Record ID"), g);
        id = new JTextField();
        g.gridx=1; g.gridwidth=2;
        form.add(id, g);
        y++; g.gridwidth=1;

        g.gridx=0; g.gridy=y;
        form.add(new JLabel("Case Title"), g);
        title = new JTextField();
        g.gridx=1; g.gridwidth=2;
        form.add(title, g);
        y++; g.gridwidth=1;

        g.gridx=0; g.gridy=y;
        form.add(new JLabel("Officer"), g);
        officer = new JTextField();
        g.gridx=1; g.gridwidth=2;
        form.add(officer, g);
        y++; g.gridwidth=1;

        g.gridx=0; g.gridy=y;
        form.add(new JLabel("Status"), g);
        status = new JComboBox<>(new String[]{"Pending","Ongoing","Solved"});
        g.gridx=1; g.gridwidth=2;
        form.add(status, g);
        y++; g.gridwidth=1;

        g.gridx=0; g.gridy=y;
        form.add(new JLabel("Date (YYYY-MM-DD)"), g);
        date = new JTextField();
        g.gridx=1; g.gridwidth=2;
        form.add(date, g);

        root.add(form, BorderLayout.CENTER);

        JButton load = UIUtils.primary("Load");
        JButton update = UIUtils.primary("Update");

        JPanel bottom = new JPanel();
        bottom.add(load);
        bottom.add(update);
        root.add(bottom, BorderLayout.SOUTH);

        load.addActionListener(e -> loadRecord());
        update.addActionListener(e -> updateRecord());

        add(root);
    }

    private void loadRecord() {
        String s = id.getText().trim();
        if (!Utils.notEmpty(s)) { Utils.warn("Enter ID."); return; }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM records WHERE id=?")) {

            ps.setInt(1, Integer.parseInt(s));
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                title.setText(rs.getString("case_title"));
                officer.setText(rs.getString("officer"));
                status.setSelectedItem(rs.getString("status"));
                date.setText(String.valueOf(rs.getDate("date")));
            } else {
                Utils.warn("Record not found.");
            }

        } catch (Exception ex) {
            Utils.error(ex.getMessage());
        }
    }

    private void updateRecord() {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE records SET case_title=?, officer=?, status=?, date=? WHERE id=?")) {

            ps.setString(1, title.getText().trim());
            ps.setString(2, officer.getText().trim());
            ps.setString(3, (String) status.getSelectedItem());
            ps.setDate(4, java.sql.Date.valueOf(date.getText().trim()));
            ps.setInt(5, Integer.parseInt(id.getText().trim()));

            ps.executeUpdate();
            Utils.info("Record updated.");
            dispose();

        } catch (Exception ex) {
            Utils.error(ex.getMessage());
        }
    }
}
