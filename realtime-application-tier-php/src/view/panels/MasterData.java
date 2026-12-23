package view.panels;

import controller.MasterDataController;
import model.MenuProduk;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class MasterData extends JPanel {

    private static final Color ACCENT_BLUE = new Color(37, 99, 235);
    private static final Color PAGE_BG = new Color(244, 247, 251);
    private static final Color BORDER_GRAY = new Color(226, 232, 240);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);

    private static final int COL_MENU = 0;
    private static final int COL_KATEGORI = 1;
    private static final int COL_HARGA_DASAR = 2;
    private static final int COL_HARGA_PROMO = 3;
    private static final int COL_STATUS = 4;
    private static final int COL_AKSI = 5;
    private static final int COL_OBJ = 6;

    private final MasterDataController controller;

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField namaField = new JTextField();
    private final JComboBox<String> kategoriCombo = new JComboBox<>(new String[]{
        "Pilih kategori", "Coffee Based", "Coffee", "Non Coffee", "Special Series",
        "Cake", "Ice Blend", "Soto", "Main Course", "Brunch", "Platter", "Bites", "Indonesian Snack"
    });
    private final JTextField hargaDasarField = new JTextField("0");
    private final JTextField hargaPromoField = new JTextField("0");
    private final JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Aktif", "Nonaktif"});

    private final JButton simpanBtn = new JButton("Simpan Menu");
    private final JButton batalBtn = new JButton("Batal");
    private final JLabel formTitleLabel = new JLabel("Tambah menu baru");

    private Integer editingId = null;
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    public MasterData() {
        this.rupiahFormat.setMaximumFractionDigits(0);
        setLayout(new BorderLayout(0, 16));
        setBackground(PAGE_BG);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        String[] cols = {"Menu", "Kategori", "Harga dasar", "Harga promo", "Status", "Aksi", "_obj"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        table = new JTable(tableModel);
        configureTable();

        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.add(buildTableCard(), BorderLayout.CENTER);
        body.add(buildFormCard(), BorderLayout.EAST);

        add(buildHeader(), BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        bindEvents();

        this.controller = new MasterDataController(this);
        this.controller.loadMenus();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);

        JLabel title = new JLabel("MASTER DATA");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(TEXT_DARK);

        JLabel subtitle = new JLabel("Kelola menu, harga, dan promo");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);

        titles.add(title);
        titles.add(subtitle);

        JLabel badge = new JLabel("Khusus Admin");
        badge.setOpaque(true);
        badge.setBackground(new Color(219, 234, 254));
        badge.setForeground(new Color(29, 78, 216));
        badge.setFont(new Font("SansSerif", Font.BOLD, 12));
        badge.setBorder(new EmptyBorder(6, 12, 6, 12));

        header.add(titles, BorderLayout.WEST);
        header.add(badge, BorderLayout.EAST);
        return header;
    }

    private JPanel buildTableCard() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_GRAY),
            new EmptyBorder(16, 16, 16, 16)
        ));

        JLabel lbl = new JLabel("Daftar menu");
        lbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        lbl.setForeground(TEXT_DARK);
        card.add(lbl, BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildFormCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(310, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_GRAY),
            new EmptyBorder(16, 16, 16, 16)
        ));

        formTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        formTitleLabel.setForeground(TEXT_DARK);
        formTitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        namaField.putClientProperty("JTextField.placeholderText", "Contoh: Cappuccino");
        hargaDasarField.putClientProperty("JTextField.placeholderText", "Rp 0");
        hargaPromoField.putClientProperty("JTextField.placeholderText", "Rp 0");

        JLabel hint = new JLabel("<html>Kosongkan jika tidak ada promo. ID menu dibuat otomatis oleh sistem.</html>");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        hint.setForeground(TEXT_MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        simpanBtn.setBackground(ACCENT_BLUE);
        simpanBtn.setForeground(Color.WHITE);
        simpanBtn.setFocusPainted(false);

        batalBtn.setBackground(Color.WHITE);
        batalBtn.setForeground(TEXT_DARK);
        batalBtn.setFocusPainted(false);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.add(simpanBtn);
        actions.add(batalBtn);

        card.add(formTitleLabel);
        card.add(Box.createVerticalStrut(14));
        card.add(fieldGroup("Nama menu", namaField));
        card.add(fieldGroup("Kategori", kategoriCombo));
        card.add(fieldGroup("Harga dasar", hargaDasarField));
        card.add(fieldGroup("Harga promo (opsional)", hargaPromoField));
        card.add(hint);
        card.add(Box.createVerticalStrut(12));
        card.add(fieldGroup("Status", statusCombo));
        card.add(Box.createVerticalStrut(8));
        card.add(actions);
        return card;
    }

    private JPanel fieldGroup(String labelText, JComponent input) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(TEXT_DARK);

        input.setPreferredSize(new Dimension(0, 34));
        p.add(lbl, BorderLayout.NORTH);
        p.add(input, BorderLayout.CENTER);
        p.add(Box.createVerticalStrut(10), BorderLayout.SOUTH);
        return p;
    }

    private void configureTable() {
        table.setRowHeight(48);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.getTableHeader().setReorderingAllowed(false);

        table.getColumnModel().getColumn(COL_OBJ).setMinWidth(0);
        table.getColumnModel().getColumn(COL_OBJ).setMaxWidth(0);
        table.getColumnModel().getColumn(COL_OBJ).setPreferredWidth(0);

        table.getColumnModel().getColumn(COL_MENU).setPreferredWidth(170);
        table.getColumnModel().getColumn(COL_KATEGORI).setPreferredWidth(110);
        table.getColumnModel().getColumn(COL_HARGA_DASAR).setPreferredWidth(95);
        table.getColumnModel().getColumn(COL_HARGA_PROMO).setPreferredWidth(95);
        table.getColumnModel().getColumn(COL_STATUS).setPreferredWidth(80);
        table.getColumnModel().getColumn(COL_AKSI).setMinWidth(145);
        table.getColumnModel().getColumn(COL_AKSI).setPreferredWidth(155);

        table.getColumnModel().getColumn(COL_HARGA_DASAR).setCellRenderer(new HargaDasarRenderer());
        table.getColumnModel().getColumn(COL_HARGA_PROMO).setCellRenderer(new HargaPromoRenderer());
        table.getColumnModel().getColumn(COL_STATUS).setCellRenderer(new StatusBadgeRenderer());
        table.getColumnModel().getColumn(COL_AKSI).setCellRenderer(new ActionButtonsRenderer());

        ActionButtonsPanel hitPanel = new ActionButtonsPanel();

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (row < 0 || col != COL_AKSI) return;

                int modelRow = table.convertRowIndexToModel(row);
                Object raw = tableModel.getValueAt(modelRow, COL_OBJ);
                if (!(raw instanceof MenuProduk menu)) return;

                Rectangle cellRect = table.getCellRect(row, col, false);
                hitPanel.setBounds(0, 0, cellRect.width, cellRect.height);
                hitPanel.doLayout();

                Point localPoint = new Point(e.getX() - cellRect.x, e.getY() - cellRect.y);
                Component hit = SwingUtilities.getDeepestComponentAt(hitPanel, localPoint.x, localPoint.y);

                if (hit == hitPanel.editBtn || SwingUtilities.isDescendingFrom(hit, hitPanel.editBtn)) {
                    fillFormForEdit(menu);
                } else if (hit == hitPanel.hapusBtn || SwingUtilities.isDescendingFrom(hit, hitPanel.hapusBtn)) {
                    int confirm = JOptionPane.showConfirmDialog(
                        MasterData.this,
                        "Hapus menu \"" + menu.getNama() + "\"?",
                        "Konfirmasi Hapus",
                        JOptionPane.YES_NO_OPTION
                    );
                    if (confirm == JOptionPane.YES_OPTION) {
                        controller.deleteMenu(menu.getId());
                    }
                }
            }
        });
    }

    private void bindEvents() {
        simpanBtn.addActionListener(e -> submitForm());
        batalBtn.addActionListener(e -> resetForm());
    }

    private void submitForm() {
        String nama = namaField.getText().trim();
        String kategori = (String) kategoriCombo.getSelectedItem();
        String status = (String) statusCombo.getSelectedItem();

        if (nama.isEmpty() || "Pilih kategori".equals(kategori)) {
            showError("Nama menu dan kategori wajib diisi.");
            return;
        }

        double hargaDasar;
        Double hargaPromo = null;
        try {
            hargaDasar = parseRupiah(hargaDasarField.getText());
            String promoRaw = hargaPromoField.getText().trim();
            if (!promoRaw.isEmpty() && !"0".equals(promoRaw)) {
                double p = parseRupiah(promoRaw);
                if (p > 0) hargaPromo = p;
            }
        } catch (NumberFormatException ex) {
            showError("Format harga tidak valid.");
            return;
        }

        MenuProduk menu = new MenuProduk(
            editingId == null ? 0 : editingId,
            nama, kategori, hargaDasar, hargaPromo, status
        );

        if (editingId == null) {
            controller.createMenu(menu);
        } else {
            controller.updateMenu(menu);
        }
    }

    private double parseRupiah(String raw) {
        String cleaned = raw.replaceAll("[^0-9.]", "");
        if (cleaned.isEmpty()) return 0;
        return Double.parseDouble(cleaned);
    }

    public void renderMenus(List<MenuProduk> menus) {
        tableModel.setRowCount(0);
        for (MenuProduk m : menus) {
            tableModel.addRow(new Object[]{
                m.getNama(),
                m.getKategori(),
                m,
                m,
                m.getStatus(),
                "",
                m
            });
        }
    }

    public void fillFormForEdit(MenuProduk m) {
        this.editingId = m.getId();
        formTitleLabel.setText("Edit menu #" + m.getId());
        simpanBtn.setText("Update Menu");
        namaField.setText(m.getNama());
        kategoriCombo.setSelectedItem(m.getKategori());
        hargaDasarField.setText(String.valueOf(Math.round(m.getHargaDasar())));
        hargaPromoField.setText(m.hasPromo() ? String.valueOf(Math.round(m.getHargaPromo())) : "0");
        statusCombo.setSelectedItem(m.getStatus());
        namaField.requestFocusInWindow();
    }

    public void resetForm() {
        this.editingId = null;
        formTitleLabel.setText("Tambah menu baru");
        simpanBtn.setText("Simpan Menu");
        namaField.setText("");
        kategoriCombo.setSelectedIndex(0);
        hargaDasarField.setText("0");
        hargaPromoField.setText("0");
        statusCombo.setSelectedItem("Aktif");
    }

    public void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public void setCategoryOptions(List<String> categories) {
    String selected = (String) kategoriCombo.getSelectedItem();
    DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
    model.addElement("Pilih kategori");
    if (categories != null) {
        for (String cat : categories) {
            if (cat != null && !cat.isBlank() && !"Pilih kategori".equals(cat)) {
                model.addElement(cat);
            }
        }
    }
    kategoriCombo.setModel(model);
    if (selected != null) {
        kategoriCombo.setSelectedItem(selected);
    }
}

public MasterDataController getController() {
    return controller;
}

    private class HargaDasarRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
            super.getTableCellRendererComponent(t, val, sel, foc, r, c);
            if (val instanceof MenuProduk m) {
                String formatted = rupiahFormat.format(m.getHargaDasar());
                if (m.hasPromo()) {
                    setText("<html><strike style='color:#94a3b8'>" + formatted + "</strike></html>");
                } else {
                    setText(formatted);
                }
            }
            return this;
        }
    }

    private class HargaPromoRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 10));
            p.setOpaque(true);
            p.setBackground(sel ? t.getSelectionBackground() : Color.WHITE);
            if (val instanceof MenuProduk m && m.hasPromo()) {
                JLabel pill = new JLabel(rupiahFormat.format(m.getHargaPromo()));
                pill.setOpaque(true);
                pill.setBackground(new Color(254, 243, 199));
                pill.setForeground(new Color(180, 83, 9));
                pill.setFont(new Font("SansSerif", Font.BOLD, 11));
                pill.setBorder(new EmptyBorder(3, 8, 3, 8));
                p.add(pill);
            } else {
                JLabel dash = new JLabel("-");
                dash.setForeground(TEXT_MUTED);
                p.add(dash);
            }
            return p;
        }
    }

    private static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 10));
            p.setOpaque(true);
            p.setBackground(sel ? t.getSelectionBackground() : Color.WHITE);
            String st = String.valueOf(val);
            JLabel badge = new JLabel(st);
            badge.setOpaque(true);
            badge.setFont(new Font("SansSerif", Font.BOLD, 11));
            badge.setBorder(new EmptyBorder(3, 8, 3, 8));
            if ("Aktif".equalsIgnoreCase(st)) {
                badge.setBackground(new Color(220, 252, 231));
                badge.setForeground(new Color(21, 128, 61));
            } else {
                badge.setBackground(new Color(254, 226, 226));
                badge.setForeground(new Color(185, 28, 28));
            }
            p.add(badge);
            return p;
        }
    }

    private static class ActionButtonsPanel extends JPanel {
        final JButton editBtn = new JButton("Edit");
        final JButton hapusBtn = new JButton("Hapus");

        ActionButtonsPanel() {
            setLayout(new FlowLayout(FlowLayout.LEFT, 6, 9));
            setOpaque(true);
            setBackground(Color.WHITE);

            editBtn.setFont(new Font("SansSerif", Font.PLAIN, 11));
            editBtn.setMargin(new Insets(3, 10, 3, 10));
            editBtn.setFocusable(false);

            hapusBtn.setFont(new Font("SansSerif", Font.PLAIN, 11));
            hapusBtn.setBackground(new Color(220, 38, 38));
            hapusBtn.setForeground(Color.WHITE);
            hapusBtn.setMargin(new Insets(3, 10, 3, 10));
            hapusBtn.setFocusable(false);

            add(editBtn);
            add(hapusBtn);
        }
    }

    private class ActionButtonsRenderer extends ActionButtonsPanel implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
            setBackground(sel ? t.getSelectionBackground() : Color.WHITE);
            return this;
        }
    }
}