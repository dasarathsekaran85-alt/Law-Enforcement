package ui;

import db.DBConnection;
import util.Utils;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class RegisterFrame extends JFrame {

    private JTextField username;
    private JPasswordField password, confirm;

    public RegisterFrame() {
        setTitle("Register");
        setSize(420, 330);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(null);
        root.setBackground(Theme.LIGHT_BG);

        JLabel t = new JLabel("Create Account");
        t.setBounds(110, 20, 300, 40);
        t.setFont(Theme.H1);
        root.add(t);

        JLabel u1 = new JLabel("Username");
        u1.setBounds(60, 90, 100, 20);
        root.add(u1);

        username = new JTextField();
        username.setBounds(160, 85, 200, 30);
        root.add(username);

        JLabel p1 = new JLabel("Password");
        p1.setBounds(60, 140, 100, 20);
        root.add(p1);

        password = new JPasswordField();
        password.setBounds(160, 135, 200, 30);
        root.add(password);

        JLabel p2 = new JLabel("Confirm");
        p2.setBounds(60, 185, 100, 20);
        root.add(p2);

        confirm = new JPasswordField();
        confirm.setBounds(160, 180, 200, 30);
        root.add(confirm);

        JButton reg = UIUtils.primary("Register");
        reg.setBounds(160, 230, 200, 35);
        root.add(reg);

        reg.addActionListener(e -> registerUser());

        add(root);
    }

    private void registerUser() {
        String u = username.getText().trim();
        String p = new String(password.getPassword());
        String c = new String(confirm.getPassword());

        if (!Utils.notEmpty(u, p, c)) {
            Utils.warn("Fill all fields.");
            return;
        }

        if (!p.equals(c)) {
            Utils.warn("Passwords do not match.");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            PreparedStatement check = con.prepareStatement(
                    "SELECT * FROM users WHERE username=?"
            );
            check.setString(1, u);
            ResultSet rs = check.executeQuery();
            if (rs.next()) {
                Utils.warn("Username already exists.");
                return;
            }

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users(username, password) VALUES(?,?)"
            );
            ps.setString(1, u);
            ps.setString(2, p);
            ps.executeUpdate();

            Utils.info("Account created.");
            dispose();

        } catch (Exception ex) {
            Utils.error(ex.getMessage());
        }
    }
}
