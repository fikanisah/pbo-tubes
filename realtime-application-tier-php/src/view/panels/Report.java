package view.panels;

import javax.swing.*;
import java.awt.*;

public class Report extends JPanel {

    public Report() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("RIWAYAT TRANSAKSI & LAPORAN");
        title.setFont(new Font("Arial", Font.BOLD, 22));

        add(title, BorderLayout.NORTH);
    }
}