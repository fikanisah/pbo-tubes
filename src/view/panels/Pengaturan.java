package view.panels;

import javax.swing.*;
import java.awt.*;

public class Pengaturan extends JPanel {

    public Pengaturan() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("PENGATURAN OKSIGEN COFFEE");
        title.setFont(new Font("Arial", Font.BOLD, 22));

        add(title, BorderLayout.NORTH);
    }
}