package ui;

import db.DBConnection;
import util.Utils;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {

    private JTextField username;
    private JPasswordField password;

    public LoginFrame() {
        setTitle("Login");
        setSize(420, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(null);
        root.setBackground(Theme.LIGHT_BG);

        JLabel title = new JLabel("Law Enforcement RMS");
        title.setBounds(80, 20, 300, 40);
        title.setFont(Theme.H1);
        title.setForeground(Theme.TEXT_DARK);
        root.add(title);

        JLabel lu = new JLabel("Username");
        lu.setBounds(60, 90, 100, 20);
        root.add(lu);

        username = new JTextField();
        username.setBounds(160, 85, 200, 30);
        root.add(username);

        JLabel lp = new JLabel("Password");
        lp.setBounds(60, 140, 100, 20);
        root.add(lp);

        password = new JPasswordField();
        password.setBounds(160, 135, 200, 30);
        root.add(password);

        JButton loginBtn = UIUtils.primary("Login");
        loginBtn.setBounds(160, 190, 200, 35);
        root.add(loginBtn);

        JButton register = new JButton("Register");
        register.setBounds(160, 235, 200, 30);
        root.add(register);

        loginBtn.addActionListener(e -> doLogin());
        register.addActionListener(e -> new RegisterFrame().setVisible(true));

        add(root);
    }

    private void doLogin() {
        String u = username.getText().trim();
        String p = new String(password.getPassword());

        if (!Utils.notEmpty(u, p)) { Utils.warn("Enter credentials."); return; }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM users WHERE username=? AND password=?"
             )) {

            ps.setString(1, u);
            ps.setString(2, p);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                new DashboardFrame().setVisible(true);
                dispose();
            } else {
                Utils.warn("Invalid username or password.");
            }

        } catch (Exception ex) {
            Utils.error(ex.getMessage());
        }
    }
}
