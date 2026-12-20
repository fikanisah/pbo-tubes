package view.panels;

import controller.PengaturanController;
import model.Kategori;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class Pengaturan extends JPanel {

    private static final Color ACCENT_BLUE = new Color(37, 99, 235);
    private static final Color PAGE_BG = new Color(244, 247, 251);
    private static final Color BORDER_GRAY = new Color(226, 232, 240);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);

    private static final int COL_NO = 0;
    private static final int COL_NAMA = 1;
    private static final int COL_JUMLAH = 2;
    private static final int COL_AKSI = 3;
    private static final int COL_OBJ = 4;

    private final PengaturanController controller;

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField namaKategoriField = new JTextField();
    private final JButton submitBtn = new JButton("Tambah Kategori");
    private final JButton batalBtn = new JButton("Batal");

    private Integer editingId = null;

    public Pengaturan() {
        setLayout(new BorderLayout(0, 16));
        setBackground(PAGE_BG);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        String[] cols = {"No", "Nama kategori", "Jumlah menu", "Aksi", "_obj"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        table = new JTable(tableModel);
        configureTable();

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCard(), BorderLayout.CENTER);

        bindEvents();

        this.controller = new PengaturanController(this);
        this.controller.loadCategories();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setOpaque(false);

        JLabel title = new JLabel("PENGATURAN");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(TEXT_DARK);

        JLabel subtitle = new JLabel("Pengelolaan kategori menu");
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

    private JPanel buildCard() {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_GRAY),
            new EmptyBorder(20, 20, 18, 20)
        ));

        JLabel sectionTitle = new JLabel("Kelola kategori menu");
        sectionTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        sectionTitle.setForeground(TEXT_DARK);

        namaKategoriField.putClientProperty("JTextField.placeholderText", "Nama kategori baru");
        namaKategoriField.setPreferredSize(new Dimension(0, 38));

        submitBtn.setBackground(ACCENT_BLUE);
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);
        submitBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        submitBtn.setPreferredSize(new Dimension(160, 38));

        batalBtn.setBackground(Color.WHITE);
        batalBtn.setForeground(TEXT_DARK);
        batalBtn.setFocusPainted(false);
        batalBtn.setPreferredSize(new Dimension(80, 38));
        batalBtn.setVisible(false);

        JPanel actionGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionGroup.setOpaque(false);
        actionGroup.add(batalBtn);
        actionGroup.add(submitBtn);

        JPanel formBar = new JPanel(new BorderLayout(12, 0));
        formBar.setOpaque(false);
        formBar.add(namaKategoriField, BorderLayout.CENTER);
        formBar.add(actionGroup, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(sectionTitle, BorderLayout.NORTH);
        top.add(formBar, BorderLayout.CENTER);

        JLabel note = new JLabel("Saat Edit diklik, tombol \"Tambah Kategori\" berubah menjadi \"Simpan Perubahan\".");
        note.setFont(new Font("SansSerif", Font.PLAIN, 11));
        note.setForeground(TEXT_MUTED);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_GRAY));
        scroll.getViewport().setBackground(Color.WHITE);

        card.add(top, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        card.add(note, BorderLayout.SOUTH);
        return card;
    }

    private void configureTable() {
        table.setRowHeight(46);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBackground(Color.WHITE);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        table.getColumnModel().getColumn(COL_OBJ).setMinWidth(0);
        table.getColumnModel().getColumn(COL_OBJ).setMaxWidth(0);
        table.getColumnModel().getColumn(COL_OBJ).setPreferredWidth(0);

        table.getColumnModel().getColumn(COL_NO).setMaxWidth(60);
        table.getColumnModel().getColumn(COL_NO).setPreferredWidth(50);
        table.getColumnModel().getColumn(COL_JUMLAH).setPreferredWidth(120);
        table.getColumnModel().getColumn(COL_AKSI).setMinWidth(145);
        table.getColumnModel().getColumn(COL_AKSI).setPreferredWidth(155);

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(COL_JUMLAH).setCellRenderer(rightRenderer);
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
                if (!(raw instanceof Kategori kategori)) return;

                Rectangle cellRect = table.getCellRect(row, col, false);
                hitPanel.setBounds(0, 0, cellRect.width, cellRect.height);
                hitPanel.doLayout();

                Point localPoint = new Point(e.getX() - cellRect.x, e.getY() - cellRect.y);
                Component hit = SwingUtilities.getDeepestComponentAt(hitPanel, localPoint.x, localPoint.y);

                if (hit == hitPanel.editBtn || SwingUtilities.isDescendingFrom(hit, hitPanel.editBtn)) {
                    fillFormForEdit(kategori);
                } else if (hit == hitPanel.hapusBtn || SwingUtilities.isDescendingFrom(hit, hitPanel.hapusBtn)) {
                    int confirm = JOptionPane.showConfirmDialog(
                        Pengaturan.this,
                        "Hapus kategori \"" + kategori.getNama() + "\"?",
                        "Konfirmasi Hapus",
                        JOptionPane.YES_NO_OPTION
                    );
                    if (confirm == JOptionPane.YES_OPTION) {
                        controller.deleteCategory(kategori.getId());
                    }
                }
            }
        });
    }

    private void bindEvents() {
        submitBtn.addActionListener(e -> submitForm());
        batalBtn.addActionListener(e -> resetForm());
    }

    private void submitForm() {
        String nama = namaKategoriField.getText().trim();
        if (nama.isEmpty()) {
            showError("Nama kategori wajib diisi.");
            return;
        }

        if (editingId == null) {
            controller.createCategory(nama);
        } else {
            controller.updateCategory(editingId, nama);
        }
    }

    public void renderCategories(List<Kategori> categories) {
        tableModel.setRowCount(0);
        int no = 1;
        for (Kategori k : categories) {
            tableModel.addRow(new Object[]{
                no++,
                k.getNama(),
                k.getJumlahMenu(),
                "",
                k
            });
        }
    }

    public void fillFormForEdit(Kategori k) {
        this.editingId = k.getId();
        namaKategoriField.setText(k.getNama());
        submitBtn.setText("Simpan Perubahan");
        batalBtn.setVisible(true);
        namaKategoriField.requestFocusInWindow();
    }

    public void resetForm() {
        this.editingId = null;
        namaKategoriField.setText("");
        submitBtn.setText("Tambah Kategori");
        batalBtn.setVisible(false);
    }

    public void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    private static class ActionButtonsPanel extends JPanel {
        final JButton editBtn = new JButton("Edit");
        final JButton hapusBtn = new JButton("Hapus");

        ActionButtonsPanel() {
            setLayout(new FlowLayout(FlowLayout.RIGHT, 6, 8));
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

    private static class ActionButtonsRenderer extends ActionButtonsPanel implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
            setBackground(sel ? t.getSelectionBackground() : Color.WHITE);
            return this;
        }
    }
}