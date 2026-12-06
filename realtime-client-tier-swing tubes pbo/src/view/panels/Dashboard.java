package view.panels;

import javax.swing.*;
import java.awt.*;

public class Dashboard extends JPanel {

    public Dashboard() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("DASHBOARD OKSIGEN COFFEE");
        title.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel info = new JLabel(
            ""
        );

        add(title, BorderLayout.NORTH);
        add(info, BorderLayout.SOUTH);
    }
}