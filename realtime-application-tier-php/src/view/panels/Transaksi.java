package view.panels;

import javax.swing.*;
import java.awt.*;

public class Transaksi extends JPanel {

    public Transaksi() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("KASIR OKSIGEN COFFEE");
        title.setFont(new Font("Arial", Font.BOLD, 22));

        add(title, BorderLayout.NORTH);
    }
}