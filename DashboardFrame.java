package ui;

import db.DBConnection;
import util.Utils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class DashboardFrame extends JFrame {

    private JLabel totalLbl, solvedLbl, pendingLbl;

    public DashboardFrame() {
        setTitle("Dashboard");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.LIGHT_BG);

        // SIDEBAR
        JPanel side = new JPanel(new GridLayout(10, 1, 0, 10));
        side.setBackground(Theme.NAVY_DARK);
        side.setBorder(new EmptyBorder(20, 10, 20, 10));

        side.add(navButton("Dashboard"));
        side.add(navButton("Add Record"));
        side.add(navButton("View Records"));
        side.add(navButton("Edit Record"));
        side.add(navButton("Logout"));

        root.add(side, BorderLayout.WEST);

        // CONTENT AREA
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Theme.LIGHT_BG);
        content.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Case Statistics");
        title.setFont(Theme.H1);
        title.setForeground(Theme.TEXT_DARK);
        content.add(title, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 3, 20, 20));
        cards.setOpaque(false);

        cards.add(makeCard("Total Cases", Theme.BLUE));
        cards.add(makeCard("Solved Cases", Theme.GREEN));
        cards.add(makeCard("Pending Cases", Theme.RED));

        content.add(cards, BorderLayout.CENTER);

        root.add(content, BorderLayout.CENTER);
        setContentPane(root);

        refreshStats();
    }

    private JButton navButton(String name) {
        JButton b = new JButton(name);
        b.setFont(Theme.H2);
        b.setBackground(Theme.NAVY_DARK);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.addActionListener(e -> navigate(name));
        return b;
    }

    private JPanel makeCard(String title, Color bg) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(bg);
        p.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel t = new JLabel(title);
        t.setFont(Theme.TEXT);
        t.setForeground(Color.WHITE);

        JLabel v = new JLabel("0", SwingConstants.RIGHT);
        v.setFont(Theme.H2);
        v.setForeground(Color.WHITE);

        p.add(t, BorderLayout.WEST);
        p.add(v, BorderLayout.EAST);

        switch (title) {
            case "Total Cases" -> totalLbl = v;
            case "Solved Cases" -> solvedLbl = v;
            case "Pending Cases" -> pendingLbl = v;
        }

        return p;
    }

    private void navigate(String name) {
        switch (name) {
            case "Add Record" -> new AddRecordFrame().setVisible(true);
            case "View Records" -> new ViewRecordsFrame().setVisible(true);
            case "Edit Record" -> new EditRecordFrame().setVisible(true);
            case "Logout" -> { new LoginFrame().setVisible(true); dispose(); }
        }
    }

    private void refreshStats() {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement()) {

            ResultSet r = st.executeQuery("SELECT COUNT(*) FROM records");
            r.next();
            totalLbl.setText(String.valueOf(r.getInt(1)));

            r = st.executeQuery("SELECT COUNT(*) FROM records WHERE status='Solved'");
            r.next();
            solvedLbl.setText(String.valueOf(r.getInt(1)));

            r = st.executeQuery("SELECT COUNT(*) FROM records WHERE status='Pending'");
            r.next();
            pendingLbl.setText(String.valueOf(r.getInt(1)));

        } catch (Exception ex) {
            Utils.error(ex.getMessage());
        }
    }
}
