package view.panels;

import api.ApiClient;
import api.DashboardApi;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import model.DashboardSummary;

import javax.swing.*;
import javax.swing.border.AbstractBorder;
import java.awt.*;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Dashboard extends JPanel {
    private static final String[] HEADS = {"No transaksi", "Waktu", "Penyajian", "Metode", "Total", "Bayar", "Kembalian", "Struk"};
    private static final int L = SwingConstants.LEFT, R = SwingConstants.RIGHT;
    private static final int[] ALIGN = {L, L, L, L, R, R, R, L};
    private static final double[] WEIGHT = {2.4, .8, 1.2, 1.2, 1, 1, 1, .7};

    private final JLabel transaksiLabel = Ui.label("...", Font.BOLD, 29, Ui.TEXT);
    private final JLabel pendapatanLabel = Ui.label("...", Font.BOLD, 29, Ui.TEXT);
    private final JLabel totalMenuLabel = Ui.label("...", Font.BOLD, 29, Ui.TEXT);
    private final JPanel riwayat = new JPanel();
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
    private Runnable onLihatSemuaReport;
    private Runnable onRefresh;

    public Dashboard() {
        rupiah.setMaximumFractionDigits(0);
        setLayout(new BorderLayout());

        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(Ui.BG);
        page.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Ui.header("DASHBOARD OKSIGEN COFFEE", "Ringkasan transaksi & menu hari ini"), BorderLayout.WEST);

        JPanel cards = new JPanel(new GridLayout(1, 3, 14, 0));
        cards.setOpaque(false);
        cards.add(stat("Total jumlah transaksi masuk", transaksiLabel));
        cards.add(stat("Total pendapatan (langsung)", pendapatanLabel));
        cards.add(stat("Total menu", totalMenuLabel));

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(head, BorderLayout.NORTH);
        top.add(cards, BorderLayout.SOUTH);

        JButton lihatSemua = Ui.button("Lihat semua di Report \u2192", Color.WHITE, Ui.BLUE, null);
        lihatSemua.addActionListener(e -> { if (onLihatSemuaReport != null) onLihatSemuaReport.run(); });
        JPanel title = new JPanel(new BorderLayout());
        title.setOpaque(false);
        title.add(Ui.label("Riwayat Transaksi Hari Ini", Font.BOLD, 14, Ui.TEXT), BorderLayout.WEST);
        title.add(lihatSemua, BorderLayout.EAST);

        JPanel tabel = Ui.card();
        tabel.add(title, BorderLayout.NORTH);
        tabel.add(riwayat, BorderLayout.CENTER);

        page.add(top, BorderLayout.NORTH);
        page.add(tabel, BorderLayout.CENTER);
        add(Ui.scroll(page));

        populateRiwayat(new JsonArray());
        ambilData();
    }

    private JPanel stat(String judul, JLabel nilai) {
        JPanel p = Ui.card();
        p.add(Ui.label(judul, Font.PLAIN, 12, Ui.MUTED), BorderLayout.NORTH);
        p.add(nilai, BorderLayout.CENTER);
        return p;
    }

    public void onRefresh(Runnable listener) { this.onRefresh = listener; }
    public void onLihatSemuaReport(Runnable listener) { this.onLihatSemuaReport = listener; }

    public void setRealtimeConnected(boolean connected) {
        // Badge realtime dihapus dari panel Dashboard
    }

    public void renderSummary(DashboardSummary s) {
        if (s == null) { kosong(); return; }
        transaksiLabel.setText(String.valueOf(s.totalTransaksi));
        pendapatanLabel.setText(rupiah.format(s.totalPendapatan));
        int jumlahMenu = s.totalHidangan > 0 ? s.totalHidangan : s.totalStok;
        totalMenuLabel.setText(String.valueOf(jumlahMenu));
    }

    public void showError(String message) {
        kosong();
        JOptionPane.showMessageDialog(this, message, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public void refreshData() {
        if (onRefresh != null) onRefresh.run();
        ambilData();
    }

    private void kosong() {
        transaksiLabel.setText("0");
        pendapatanLabel.setText(rupiah.format(0));
        totalMenuLabel.setText("0");
    }

    private record Data(JsonObject ringkasan, JsonArray riwayat) {}

    private void ambilData() {
        new SwingWorker<Data, Void>() {
            @Override protected Data doInBackground() throws Exception {
                JsonElement res = new DashboardApi().getSummary();
                if (res == null || !res.isJsonObject()) throw new Exception("Respons API kosong atau tidak valid");
                JsonObject o = res.getAsJsonObject();
                if (o.has("data") && o.get("data").isJsonObject()) o = o.getAsJsonObject("data");
                else if (o.has("summary") && o.get("summary").isJsonObject()) o = o.getAsJsonObject("summary");

                JsonArray trx = new JsonArray();
                try {
                    JsonElement t = ApiClient.get("/transaksi.php");
                    if (t != null && t.isJsonObject() && t.getAsJsonObject().has("data")
                            && t.getAsJsonObject().get("data").isJsonArray()) {
                        trx = t.getAsJsonObject().getAsJsonArray("data");
                    }
                } catch (Exception e) {
                    System.err.println("Gagal memuat riwayat: " + e.getMessage());
                }
                return new Data(o, trx);
            }

            @Override protected void done() {
                try {
                    Data d = get();
                    transaksiLabel.setText(String.valueOf((long) angka(d.ringkasan(), "total_transaksi_hari_ini", "total_transaksi")));
                    pendapatanLabel.setText(rupiah.format(angka(d.ringkasan(), "total_pendapatan_hari_ini", "total_pendapatan")));
                    totalMenuLabel.setText(String.valueOf((long) angka(
                        d.ringkasan(), "total_hidangan", "total_menu", "total_stok", "total_stock"
                    )));
                    populateRiwayat(d.riwayat());
                } catch (Exception e) {
                    showError("Gagal mengambil data dashboard:\n" + e.getMessage());
                }
            }
        }.execute();
    }

    private void populateRiwayat(JsonArray arr) {
        List<Component[]> rows = new ArrayList<>();
        for (int i = 0; i < Math.min(arr.size(), 25); i++) {
            if (!arr.get(i).isJsonObject()) continue;
            JsonObject o = arr.get(i).getAsJsonObject();
            String no = teks(o, "no_transaksi", "kode_transaksi");
            String waktu = teks(o, "waktu", "tanggal");
            Matcher jam = Pattern.compile("\\d{2}:\\d{2}").matcher(waktu);
            if (jam.find()) waktu = jam.group();
            boolean takeAway = (int) angka(o, "id_kategori_penyajian") == 2;
            String penyajian = takeAway ? "Take Away" : "Dine In";
            String metode = switch ((int) angka(o, "id_metode_pembayaran")) {
                case 0, 1 -> "Tunai";
                case 2, 3 -> "Qris";
                case 4 -> "Kartu Debit";
                default -> "Lainnya";
            };
            String total = rupiah.format(angka(o, "total_bayar", "total", "total_transaksi"));
            String bayar = rupiah.format(angka(o, "uang_bayar"));
            String kembali = rupiah.format(angka(o, "uang_kembali"));
            String detail = "No: " + no + "\nWaktu: " + waktu + "\nPenyajian: " + penyajian + "\nMetode: " + metode
                + "\nTotal: " + total + "\nBayar: " + bayar + "\nKembalian: " + kembali;

            JButton lihat = Ui.button("Lihat", Color.WHITE, Ui.TEXT, Ui.LINE);
            lihat.addActionListener(e -> JOptionPane.showMessageDialog(this, detail, "Detail Struk", JOptionPane.INFORMATION_MESSAGE));
            rows.add(new Component[]{sel(no), sel(waktu),
                Ui.badge(penyajian, takeAway ? Ui.AMBER_BG : Ui.BLUE_BG, takeAway ? Ui.AMBER : Ui.BLUE_DARK),
                sel(metode), sel(total), sel(bayar), sel(kembali), lihat});
        }
        Ui.fillGrid(riwayat, HEADS, ALIGN, WEIGHT, rows);
    }

    private JLabel sel(String s) { return Ui.label(s, Font.PLAIN, 12, Ui.TEXT); }

    private static String teks(JsonObject o, String... keys) {
        for (String k : keys) if (o.has(k) && !o.get(k).isJsonNull()) return o.get(k).getAsString();
        return "-";
    }

    private static double angka(JsonObject o, String... keys) {
        try { return Double.parseDouble(teks(o, keys)); } catch (NumberFormatException e) { return 0; }
    }
}

/** Warna, font, dan komponen bersama sesuai mockup. */
final class Ui {
    static final Color BG = new Color(0xF8FAFC), LINE = new Color(0xE2E8F0), TEXT = new Color(0x0F172A),
        MUTED = new Color(0x475569), BLUE = new Color(0x2563EB), NAVY = new Color(0x1E293B),
        GREEN = new Color(0x166534), GREEN_BG = new Color(0xDCFCE7),
        AMBER = new Color(0x92400E), AMBER_BG = new Color(0xFEF3C7),
        BLUE_DARK = new Color(0x1E40AF), BLUE_BG = new Color(0xDBEAFE);

    static Font font(int style, int size) { return new Font("Segoe UI", style, size); }

    static JLabel label(String text, int style, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    private static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g2;
    }

    static final class Round extends AbstractBorder {
        private final Color color;
        Round(Color color) { this.color = color; }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = smooth(g);
            g2.setColor(color);
            g2.drawRoundRect(x, y, w - 1, h - 1, 12, 12);
            g2.dispose();
        }
    }

    static JPanel card() {
        JPanel p = new JPanel(new BorderLayout(0, 12)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(new Round(LINE),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        return p;
    }

    static JButton button(String text, Color bg, Color fg, Color line) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(isEnabled() ? bg : LINE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                if (line != null || isFocusOwner()) {
                    g2.setColor(isFocusOwner() ? TEXT : line);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(font(Font.BOLD, 12));
        b.setForeground(fg);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    static JLabel badge(String text, Color bg, Color fg) {
        JLabel l = new JLabel(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(font(Font.BOLD, 11));
        l.setBackground(bg);
        l.setForeground(fg);
        l.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return l;
    }

    static JPanel flow(int align, Component... items) {
        JPanel p = new JPanel(new FlowLayout(align, 4, 0));
        p.setOpaque(false);
        for (Component c : items) p.add(c);
        return p;
    }

    /** Tabel ringan berisi komponen asli, jadi tombol di dalamnya langsung bisa diklik. */
    static void fillGrid(JPanel grid, String[] heads, int[] align, double[] weight, List<Component[]> rows) {
        grid.removeAll();
        grid.setLayout(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;
        for (int r = -1; r < rows.size(); r++) {
            for (int c = 0; c < heads.length; c++) {
                Component item = r < 0 ? label(heads[c], Font.BOLD, 12, MUTED) : rows.get(r)[c];
                JPanel cell = new JPanel(new GridBagLayout());
                cell.setOpaque(false);
                cell.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, r < 0 ? 2 : 1, 0, LINE),
                    BorderFactory.createEmptyBorder(7, 6, 7, 6)));
                GridBagConstraints in = new GridBagConstraints();
                in.weightx = 1;
                in.anchor = align[c] == SwingConstants.RIGHT ? GridBagConstraints.EAST : GridBagConstraints.WEST;
                cell.add(item, in);
                g.gridx = c;
                g.gridy = r + 1;
                g.weightx = weight[c];
                grid.add(cell, g);
            }
        }
        grid.revalidate();
        grid.repaint();
    }

    static JScrollPane scroll(JPanel content) {
        class Page extends JPanel implements Scrollable {
            Page() { super(new BorderLayout()); setBackground(BG); add(content, BorderLayout.NORTH); }
            @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
            @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
            @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height; }
            @Override public boolean getScrollableTracksViewportWidth() { return true; }
            @Override public boolean getScrollableTracksViewportHeight() { return false; }
        }
        JScrollPane s = new JScrollPane(new Page());
        s.setBorder(null);
        return s;
    }

    static JPanel header(String title, String subtitle) {
        JPanel box = new JPanel(new GridLayout(2, 1));
        box.setOpaque(false);
        box.add(label(title, Font.BOLD, 23, TEXT));
        box.add(label(subtitle, Font.PLAIN, 12, MUTED));
        return box;
    }
}