package ui;

import javax.swing.*;
import java.awt.*;

public class UIUtils {

    public static JButton primary(String text) {
        JButton b = new JButton(text);
        b.setBackground(Theme.BLUE);
        b.setForeground(Color.WHITE);
        b.setFont(Theme.H2);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return b;
    }

    public static JPanel page() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.LIGHT_BG);
        return p;
    }
}
