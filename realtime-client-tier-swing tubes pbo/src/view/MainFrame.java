
package view;

import api.RealtimeClient;
import api.TransaksiApi;
import controller.LoginController;
import controller.TransaksiMvcController;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import view.panels.Dashboard;
import view.panels.MasterData;
import view.panels.Pengaturan;
import view.panels.Report;
import view.panels.Transaksi;
import view.panels.Login;

public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private final Dashboard dashboardPanel;
    private final MasterData masterDataPanel;
    private final Transaksi transaksiPanel;
    private final Report reportPanel;
    private final Pengaturan pengaturanPanel;

    private TransaksiMvcController transaksiController;
    private RealtimeClient realtimeClient;

    private static final Color SIDEBAR_BG = new Color(30, 41, 59);
    private static final Color SIDEBAR_HOVER = new Color(51, 65, 85);
    private static final Color SIDEBAR_ACTIVE = new Color(37, 99, 235);
    private static final Color TEXT_COLOR = new Color(241, 245, 249);
    private static final Color LOGOUT_COLOR = new Color(185, 28, 28);

    private final String userRole;

    public MainFrame(String role) {

        this.userRole = role == null
                ? ""
                : role.trim().toLowerCase(Locale.ROOT);

        if (!userRole.equals("admin")
                && !userRole.equals("kasir")
                && !userRole.equals("cashier")) {

            throw new IllegalArgumentException(
                "Role pengguna tidak dikenali: " + role
            );
        }

        setTitle("Oksigen Coffee - Point of Sale");
        setSize(1150, 700);
        setMinimumSize(new Dimension(950, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        dashboardPanel = new Dashboard();
        masterDataPanel = new MasterData();
        transaksiPanel = new Transaksi();
        reportPanel = new Report();
        pengaturanPanel = new Pengaturan();

        Map<String, JPanel> menus = new LinkedHashMap<>();

        menus.put("Dashboard", dashboardPanel);

        if (userRole.equals("admin")) {

            menus.put("Master Data", masterDataPanel);
            menus.put("Report", reportPanel);
            menus.put("Pengaturan", pengaturanPanel);

        } else {

            menus.put("Transaksi", transaksiPanel);
        }

        for (Map.Entry<String, JPanel> entry : menus.entrySet()) {
            contentPanel.add(entry.getValue(), entry.getKey());
        }

        JPanel sidebar = createSidebar(menus);

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        initTransaksiController();

        selectMenu("Dashboard");

        initRealtime();
    }

    private void initTransaksiController() {

        try {

            TransaksiApi transaksiApi = new TransaksiApi();

            this.transaksiController = new TransaksiMvcController(
                transaksiApi,
                this.transaksiPanel,
                () -> {
                    refreshPanelIfSupported(dashboardPanel);
                    refreshPanelIfSupported(reportPanel);
                }
            );

            this.transaksiController.attach();

        } catch (Throwable ex) {

            System.err.println(
                "[MainFrame] Gagal memasang TransaksiMvcController: "
                + ex.getMessage()
            );

            ex.printStackTrace();
        }
    }

    private void initRealtime() {

        realtimeClient = new RealtimeClient(
            "ws://127.0.0.1:3001",
            (event, rawJson) -> SwingUtilities.invokeLater(() -> {

                if (event == null || event.isBlank()) {
                    return;
                }

                if (event.startsWith("hidangan:")
                        || "menu_updated".equals(event)) {

                    masterDataPanel.getController().reloadFromRealtime();
                    pengaturanPanel.getController().reloadFromRealtime();

                    refreshPanelIfSupported(dashboardPanel);
                    refreshPanelIfSupported(transaksiPanel);

                } else if (event.startsWith("kategori:")
                        || "kategori_updated".equals(event)) {

                    pengaturanPanel.getController().reloadFromRealtime();
                    masterDataPanel.getController().syncCategoriesFromApi();

                } else if ("transaksi_baru".equals(event)
                        || "transaksi_updated".equals(event)
                        || event.startsWith("transaksi:")) {

                    onTransaksiRealtimeEvent(event);
                }
            })
        );

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {
                disconnectRealtime();
            }
        });

        realtimeClient.connect();
    }

    private void disconnectRealtime() {

        if (realtimeClient != null) {

            realtimeClient.disconnect();
            realtimeClient = null;
        }
    }

    private void onTransaksiRealtimeEvent(String event) {

        refreshPanelIfSupported(dashboardPanel);
        refreshPanelIfSupported(reportPanel);

        System.out.println(
            "[MainFrame] Event diterima: " + event
        );
    }

    private void refreshPanelIfSupported(JPanel panel) {

        try {

            panel.getClass().getMethod("refreshData").invoke(panel);

        } catch (NoSuchMethodException ignored) {

            // Panel belum mempunyai method refreshData()

        } catch (Exception ex) {

            System.err.println(
                "[MainFrame] Gagal refresh "
                + panel.getClass().getSimpleName()
                + ": " + ex.getMessage()
            );
        }
    }

    private JPanel createSidebar(Map<String, JPanel> menus) {

        JPanel sidebar = new JPanel();

        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(220, 0));

        sidebar.setBorder(
            BorderFactory.createEmptyBorder(16, 10, 16, 10)
        );

        JLabel brandLabel = new JLabel("OKSIGEN COFFEE");

        brandLabel.setForeground(Color.WHITE);
        brandLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        brandLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        brandLabel.setBorder(
            BorderFactory.createEmptyBorder(4, 10, 4, 10)
        );

        JLabel subLabel = new JLabel("Point of Sale");

        subLabel.setForeground(new Color(148, 163, 184));
        subLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        subLabel.setBorder(
            BorderFactory.createEmptyBorder(0, 10, 18, 10)
        );

        sidebar.add(brandLabel);
        sidebar.add(subLabel);

        for (String menuName : menus.keySet()) {

            JButton btn = createNavButton(menuName);

            navButtons.put(menuName, btn);

            sidebar.add(btn);
            sidebar.add(Box.createVerticalStrut(6));
        }

        sidebar.add(Box.createVerticalGlue());

        // Tombol Logout
        JButton logoutButton = new JButton("Logout");

        logoutButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutButton.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 42)
        );
        logoutButton.setPreferredSize(new Dimension(200, 42));

        logoutButton.setHorizontalAlignment(SwingConstants.LEFT);
        logoutButton.setFont(new Font("SansSerif", Font.BOLD, 13));

        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(LOGOUT_COLOR);

        logoutButton.setFocusPainted(false);
        logoutButton.setBorderPainted(false);
        logoutButton.setOpaque(true);

        logoutButton.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        logoutButton.setBorder(
            BorderFactory.createEmptyBorder(8, 14, 8, 14)
        );

        logoutButton.addActionListener(e -> prosesLogout());

        logoutButton.addMouseListener(new java.awt.event.MouseAdapter() {

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                logoutButton.setBackground(new Color(153, 27, 27));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                logoutButton.setBackground(LOGOUT_COLOR);
            }
        });

        sidebar.add(logoutButton);

        return sidebar;
    }

    private JButton createNavButton(String text) {

        JButton button = new JButton(text);

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 42)
        );

        button.setPreferredSize(new Dimension(200, 42));

        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));

        button.setForeground(TEXT_COLOR);
        button.setBackground(SIDEBAR_BG);

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        button.setBorder(
            BorderFactory.createEmptyBorder(8, 14, 8, 14)
        );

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

        if (!navButtons.containsKey(menuName)) {
            return;
        }

        cardLayout.show(contentPanel, menuName);

        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {

            boolean isSelected = entry.getKey().equals(menuName);

            entry.getValue().setBackground(
                isSelected ? SIDEBAR_ACTIVE : SIDEBAR_BG
            );
        }

        if ("Dashboard".equals(menuName)) {

            refreshPanelIfSupported(dashboardPanel);

        } else if ("Transaksi".equals(menuName)) {

            refreshPanelIfSupported(transaksiPanel);
        }
    }

    private void prosesLogout() {

        int pilihan = JOptionPane.showConfirmDialog(
            this,
            "Apakah Anda yakin ingin logout?",
            "Konfirmasi Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        // Putuskan koneksi realtime sebelum keluar.
        disconnectRealtime();

        // Tutup halaman utama.
        dispose();

        // Tampilkan kembali halaman login.
        SwingUtilities.invokeLater(() -> {

            Login loginPanel = new Login();

            JFrame loginFrame = new JFrame(
                "Login - Oksigen Coffee"
            );

            loginFrame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
            );

            loginFrame.setContentPane(loginPanel);
            loginFrame.setSize(500, 550);
            loginFrame.setResizable(false);
            loginFrame.setLocationRelativeTo(null);

            new LoginController(loginPanel, loginFrame);

            loginFrame.setVisible(true);
        });
    }
}
