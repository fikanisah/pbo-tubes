package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import view.panels.Dashboard;
import view.panels.ManajemenUser;
import view.panels.MasterData;
import view.panels.Pengaturan;
import view.panels.Report;
import view.panels.Transaksi;

public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private static final Color SIDEBAR_BG = new Color(30, 41, 59);      // Slate gelap
    private static final Color SIDEBAR_HOVER = new Color(51, 65, 85);   // Hover
    private static final Color SIDEBAR_ACTIVE = new Color(37, 99, 235); // Biru aktif
    private static final Color TEXT_COLOR = new Color(241, 245, 249);

    public MainFrame() {
        setTitle("Oksigen Coffee - Point of Sale");
        setSize(1150, 700);
        setMinimumSize(new Dimension(950, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Daftarkan panel sesuai urutan yang diminta
        Map<String, JPanel> menus = new LinkedHashMap<>();
        menus.put("Dashboard", new Dashboard());
        menus.put("Master Data", new MasterData());
        menus.put("Transaksi", new Transaksi());
        menus.put("Report", new Report());
        menus.put("Manajemen User", new ManajemenUser());
        menus.put("Pengaturan", new Pengaturan());

        JPanel sidebar = createSidebar(menus);
        for (Map.Entry<String, JPanel> entry : menus.entrySet()) {
            contentPanel.add(entry.getValue(), entry.getKey());
        }

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        // Tampilkan menu pertama sebagai default aktif
        selectMenu("Dashboard");
    }

    private JPanel createSidebar(Map<String, JPanel> menus) {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 10, 16, 10));

        JLabel brandLabel = new JLabel("OKSIGEN COFFEE");
        brandLabel.setForeground(Color.WHITE);
        brandLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        brandLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandLabel.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        JLabel subLabel = new JLabel("Point of Sale");
        subLabel.setForeground(new Color(148, 163, 184));
        subLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        subLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 18, 10));

        sidebar.add(brandLabel);
        sidebar.add(subLabel);

        for (String menuName : menus.keySet()) {
            JButton btn = createNavButton(menuName);
            navButtons.put(menuName, btn);
            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(6));
        }

        return sidebar;
    }

    private JButton createNavButton(String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setPreferredSize(new Dimension(200, 42));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(TEXT_COLOR);
        button.setBackground(SIDEBAR_BG);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

        button.addActionListener(e -> selectMenu(text));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (!SIDEBAR_ACTIVE.equals(button.getBackground())) {
                    button.setBackground(SIDEBAR_HOVER);
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (!SIDEBAR_ACTIVE.equals(button.getBackground())) {
                    button.setBackground(SIDEBAR_BG);
                }
            }
        });

        return button;
    }

    private void selectMenu(String menuName) {
        cardLayout.show(contentPanel, menuName);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean isSelected = entry.getKey().equals(menuName);
            entry.getValue().setBackground(isSelected ? SIDEBAR_ACTIVE : SIDEBAR_BG);
        }
    }
}