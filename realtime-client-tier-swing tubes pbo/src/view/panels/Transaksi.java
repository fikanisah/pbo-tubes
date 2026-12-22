package view.panels;

import api.ApiClient;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import model.CartItem;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Transaksi extends JPanel {
    private static final String[] HARGA_NORMAL = {
        "harga_dasar", "harga", "harga_jual", "harga_normal", "harga_satuan", "harga_menu", "price"
    };
    private static final int L = SwingConstants.LEFT, R = SwingConstants.RIGHT;

    private static final String[] MENU_HEADERS = {"Menu", "Kategori", "Harga", "Aksi"};
    private static final int[] MENU_ALIGNS = {L, L, R, R};
    private static final double[] MENU_WEIGHTS = {1.35, 0.85, 1.45, 0.95};

    private final JTextField searchField = new JTextField();
    private final JComboBox<String> penyajianCombo = new JComboBox<>(new String[]{"Dine In", "Take Away"});
    private final JComboBox<String> metodeCombo = new JComboBox<>(new String[]{"Tunai", "QRIS", "Kartu Debit"});
    private final JTextField bayarField = new JTextField("Rp 0");
    private final JButton cetakButton = Ui.button("Cetak Struk", Ui.BLUE, Color.WHITE, null);
    private final JButton simpanButton = Ui.button("Simpan Transaksi", Ui.LINE, Ui.MUTED, null);

    private final JPanel menuGrid = new JPanel();
    private final JPanel cartGrid = new JPanel();
    private final JLabel lblSubtotal = nilai(13, Ui.MUTED);
    private final JLabel lblLayanan = nilai(13, Ui.MUTED);
    private final JLabel lblPajak = nilai(13, Ui.MUTED);
    private final JLabel lblTotal = nilai(21, Ui.TEXT);
    private final JLabel lblKembalian = nilai(18, Ui.GREEN);

    private final List<JsonObject> menuCache = new ArrayList<>();
    private final List<CartRow> cartRows = new ArrayList<>();
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    private Runnable onCetak, onSimpan, onUbah;

    public Transaksi() {
        rupiah.setMaximumFractionDigits(0);
        setLayout(new BorderLayout());

        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setBackground(Ui.BG);
        page.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Ui.header("KASIR OKSIGEN COFFEE", "Pilih menu, atur jumlah di keranjang, lalu bayar"), BorderLayout.WEST);

        JPanel kolom = new JPanel(new GridLayout(1, 2, 14, 0));
        kolom.setOpaque(false);
        kolom.add(atas(kartuMenu()));
        kolom.add(atas(kartuKeranjang()));

        page.add(head, BorderLayout.NORTH);
        page.add(kolom, BorderLayout.CENTER);
        add(Ui.scroll(page));

        pasangEvent();
        recalc();
        renderMenu();
        refreshData();
    }

    private JPanel kartuMenu() {
        JPanel card = Ui.card();
        JPanel top = tumpuk();
        top.add(Ui.label("Daftar menu", Font.BOLD, 14, Ui.TEXT));
        searchField.putClientProperty("JTextField.placeholderText", "Cari menu (contoh: Americano)");
        searchField.setToolTipText("Cari menu (contoh: Americano)");
        gaya(searchField);
        top.add(searchField);
        card.add(top, BorderLayout.NORTH);
        card.add(menuGrid, BorderLayout.CENTER);
        card.add(Ui.label(
            "<html>Klik Tambah, menu masuk ke keranjang dengan jumlah 1. Jumlah diubah di keranjang.</html>",
            Font.PLAIN, 11, Ui.MUTED
        ), BorderLayout.SOUTH);
        return card;
    }

    private JPanel kartuKeranjang() {
        JPanel card = Ui.card();
        JPanel top = tumpuk();
        top.add(Ui.label("Keranjang", Font.BOLD, 14, Ui.TEXT));
        top.add(Ui.label("Penyajian", Font.PLAIN, 12, Ui.MUTED));
        gaya(penyajianCombo);
        top.add(penyajianCombo);

        JPanel bawah = tumpuk();
        bawah.add(baris("Subtotal", lblSubtotal, 13));
        bawah.add(baris("Biaya layanan 5% (khusus Dine In)", lblLayanan, 13));
        bawah.add(baris("Pajak restoran 10%", lblPajak, 13));
        bawah.add(baris("Total", lblTotal, 15));
        bawah.add(Ui.label("Metode pembayaran", Font.PLAIN, 12, Ui.MUTED));
        gaya(metodeCombo);
        bawah.add(metodeCombo);
        bawah.add(Ui.label("Uang bayar", Font.PLAIN, 12, Ui.MUTED));
        gaya(bayarField);
        bawah.add(bayarField);
        bawah.add(baris("Kembalian", lblKembalian, 14));

        cetakButton.setPreferredSize(new Dimension(0, 34));
        simpanButton.setPreferredSize(new Dimension(0, 34));
        bawah.add(cetakButton);
        simpanButton.setEnabled(false);
        bawah.add(simpanButton);

        JLabel info = Ui.label("Tombol Simpan Transaksi aktif setelah struk dicetak.", Font.PLAIN, 11, Ui.MUTED);
        info.setHorizontalAlignment(SwingConstants.CENTER);
        bawah.add(info);

        card.add(top, BorderLayout.NORTH);
        card.add(cartGrid, BorderLayout.CENTER);
        card.add(bawah, BorderLayout.SOUTH);
        return card;
    }

    private void pasangEvent() {
        dengar(searchField, this::renderMenu);
        dengar(bayarField, this::berubah);
        penyajianCombo.addActionListener(e -> berubah());
        metodeCombo.addActionListener(e -> berubah());
        bayarField.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) {
                SwingUtilities.invokeLater(bayarField::selectAll);
            }
            @Override public void focusLost(java.awt.event.FocusEvent e) {
                String rapi = rupiah.format(getUangBayar());
                if (!rapi.equals(bayarField.getText())) bayarField.setText(rapi);
            }
        });
        cetakButton.addActionListener(e -> {
            if (cartRows.isEmpty()) { showError("Keranjang masih kosong."); return; }
            if (onCetak != null) onCetak.run();
            else { setSimpanEnabled(true); showInfo("Struk siap. Tombol Simpan Transaksi aktif."); }
        });
        simpanButton.addActionListener(e -> {
            if (onSimpan != null) onSimpan.run();
            else showError("Controller belum terpasang. Cek inisialisasi TransaksiMvcController di MainFrame.");
        });
    }

    private void berubah() {
        setSimpanEnabled(false);
        recalc();
        if (onUbah != null) onUbah.run();
    }

    private void ubahQty(CartRow row, int delta) {
        row.qty += delta;
        if (row.qty <= 0) cartRows.remove(row);
        berubah();
    }

    private void tambah(int hidanganId, String nama, double harga, boolean promo) {
        for (CartRow r : cartRows) {
            if ((hidanganId > 0 && r.hidanganId == hidanganId) || (hidanganId <= 0 && r.nama.equals(nama))) {
                ubahQty(r, 1);
                return;
            }
        }
        cartRows.add(new CartRow(hidanganId, nama, harga, promo));
        berubah();
    }

    private void recalc() {
        List<Component[]> rows = new ArrayList<>();
        double subtotal = 0;
        for (CartRow r : cartRows) {
            double sub = r.harga * r.qty;
            subtotal += sub;
            JButton kurang = kecil("-", () -> ubahQty(r, -1));
            JButton plus = kecil("+", () -> ubahQty(r, 1));
            JButton hapus = kecil("x", () -> { cartRows.remove(r); berubah(); });
            JPanel nama = r.promo
                ? Ui.flow(FlowLayout.LEFT, sel(r.nama), Ui.badge("Promo", Ui.AMBER_BG, Ui.AMBER))
                : Ui.flow(FlowLayout.LEFT, sel(r.nama));
            rows.add(new Component[]{
                nama,
                Ui.flow(FlowLayout.RIGHT, kurang, sel(String.valueOf(r.qty)), plus),
                sel(rupiah.format(sub)),
                hapus
            });
        }
        Ui.fillGrid(cartGrid, new String[]{"Item", "Qty", "Subtotal", ""},
            new int[]{L, R, R, R}, new double[]{2, 1, 1, .45}, rows);

        long layanan = "Dine In".equals(getSelectedPenyajian()) ? Math.round(subtotal * 0.05) : 0;
        long pajak = Math.round((subtotal + layanan) * 0.10);
        double total = subtotal + layanan + pajak;
        tampilkan(subtotal, layanan, pajak, total, Math.max(0, getUangBayar() - total));
    }

    private void tampilkan(double subtotal, double layanan, double pajak, double total, double kembali) {
        lblSubtotal.setText(rupiah.format(subtotal));
        lblLayanan.setText(rupiah.format(layanan));
        lblPajak.setText(rupiah.format(pajak));
        lblTotal.setText(rupiah.format(total));
        lblKembalian.setText(rupiah.format(kembali));
    }

    private void renderMenu() {
        String q = searchField.getText().trim().toLowerCase(Locale.ROOT);
        List<Component[]> rows = new ArrayList<>();
        for (JsonObject o : menuCache) {
            String nama = teks(o, "nama", "nama_hidangan");
            if (!nama.toLowerCase(Locale.ROOT).contains(q)) continue;
            int hidanganId = (int) Math.round(angka(o, "id", "id_hidangan"));
            double normal = 0;
            for (String k : HARGA_NORMAL) if (normal <= 0) normal = angka(o, k);
            double promo = angka(o, "harga_promo");
            boolean adaPromo = promo > 0 && promo < normal;
            double harga = promo > 0 ? promo : normal;

            JLabel hargaLbl = sel(rupiah.format(harga));
            hargaLbl.setMinimumSize(new Dimension(105, 26));
            hargaLbl.setHorizontalAlignment(SwingConstants.RIGHT);

            JComponent kolomHarga = hargaLbl;
            if (adaPromo) {
                JPanel p = new JPanel(new GridLayout(2, 1, 0, 2));
                p.setOpaque(false);
                JLabel coret = Ui.label("<html><strike>" + rupiah.format(normal) + "</strike></html>", Font.PLAIN, 12, Ui.MUTED);
                coret.setHorizontalAlignment(SwingConstants.RIGHT);
                p.add(coret);
                p.add(Ui.badge("Promo " + rupiah.format(promo), Ui.AMBER_BG, Ui.AMBER));
                kolomHarga = p;
            }
            JButton add = Ui.button("+ Tambah", Ui.BLUE, Color.WHITE, null);
            add.setMinimumSize(new Dimension(92, 28));
            add.addActionListener(e -> tambah(hidanganId, nama, harga, adaPromo));
            rows.add(new Component[]{sel(nama), sel(teks(o, "kategori", "nama_kategori")), kolomHarga, add});
        }
        Ui.fillGrid(menuGrid, MENU_HEADERS, MENU_ALIGNS, MENU_WEIGHTS, rows);
    }

    // === Adapter MVC & WebSocket ===
    public boolean isCartEmpty() { return cartRows.isEmpty(); }

    public List<CartItem> getCartItems() {
        List<CartItem> out = new ArrayList<>();
        for (CartRow r : cartRows) {
            out.add(new CartItem(r.hidanganId, r.nama, r.harga, r.promo, r.qty));
        }
        return out;
    }

    public void setRealtimeConnected(boolean connected) {
        // Badge realtime dihapus dari panel Transaksi
    }

    public void onPenyajianOrBayarChanged(Runnable l) { onUbah = l; }
    public void onCetakStruk(Runnable l) { onCetak = l; }
    public void onSimpanTransaksi(Runnable l) { onSimpan = l; }
    public String getSelectedPenyajian() { return String.valueOf(penyajianCombo.getSelectedItem()); }
    public String getSelectedMetode() { return String.valueOf(metodeCombo.getSelectedItem()); }

    public void setSimpanEnabled(boolean enabled) {
        simpanButton.setEnabled(enabled);
        simpanButton.setForeground(enabled ? Ui.TEXT : Ui.MUTED);
    }

    public double getUangBayar() {
        String raw = bayarField.getText().replaceAll("[^0-9]", "");
        return raw.isEmpty() ? 0 : Double.parseDouble(raw);
    }

    public void renderCart(List<?> cart, double subtotal, double layanan, double pajak, double total, double kembalian) {
        if ((cart == null || cart.isEmpty()) && !cartRows.isEmpty()) {
            recalc();
            return;
        }
        tampilkan(subtotal, layanan, pajak, total, kembalian);
    }

    public void resetKeranjang() {
        cartRows.clear();
        bayarField.setText("Rp 0");
        berubah();
    }

    public void showInfo(String m) { JOptionPane.showMessageDialog(this, m, "Informasi", JOptionPane.INFORMATION_MESSAGE); }
    public void showError(String m) { JOptionPane.showMessageDialog(this, m, "Kesalahan", JOptionPane.ERROR_MESSAGE); }

    public void refreshData() {
        new SwingWorker<List<JsonObject>, Void>() {
            @Override protected List<JsonObject> doInBackground() throws Exception {
                JsonElement el = ApiClient.get("/hidangan.php");
                List<JsonObject> out = new ArrayList<>();
                if (el != null && el.isJsonObject() && el.getAsJsonObject().has("data")
                        && el.getAsJsonObject().get("data").isJsonArray()) {
                    for (JsonElement item : el.getAsJsonObject().getAsJsonArray("data")) {
                        if (item.isJsonObject()) out.add(item.getAsJsonObject());
                    }
                }
                return out;
            }
            @Override protected void done() {
                try {
                    List<JsonObject> hasil = get();
                    menuCache.clear();
                    menuCache.addAll(hasil);
                    renderMenu();
                } catch (Exception e) {
                    showError("Gagal memuat menu:\n" + e.getMessage());
                }
            }
        }.execute();
    }

    // === Pembantu ===
    private static String teks(JsonObject o, String... keys) {
        for (String k : keys) if (o.has(k) && !o.get(k).isJsonNull()) return o.get(k).getAsString();
        return "-";
    }

    private static double angka(JsonObject o, String... keys) {
        for (String key : keys) {
            if (!o.has(key) || o.get(key).isJsonNull()) continue;
            try {
                double val = Double.parseDouble(o.get(key).getAsString().replaceAll("[^0-9.-]", "").trim());
                if (val != 0) return val;
            } catch (NumberFormatException ignored) {}
        }
        return 0;
    }

    private static JLabel nilai(int size, Color c) {
        JLabel l = Ui.label("Rp 0", size > 13 ? Font.BOLD : Font.PLAIN, size, c);
        l.setHorizontalAlignment(SwingConstants.RIGHT);
        return l;
    }

    private JLabel sel(String s) { return Ui.label(s, Font.PLAIN, 12, Ui.TEXT); }

    private JButton kecil(String text, Runnable aksi) {
        JButton b = Ui.button(text, Color.WHITE, Ui.TEXT, Ui.LINE);
        b.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        b.addActionListener(e -> aksi.run());
        return b;
    }

    private static JPanel baris(String judul, JLabel nilai, int size) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(Ui.label(judul, Font.PLAIN, size, size > 13 ? Ui.TEXT : Ui.MUTED), BorderLayout.WEST);
        p.add(nilai, BorderLayout.EAST);
        return p;
    }

    private static JPanel tumpuk() {
        JPanel p = new JPanel(new GridBagLayout()) {
            @Override protected void addImpl(Component c, Object ignored, int index) {
                GridBagConstraints g = new GridBagConstraints();
                g.gridx = 0;
                g.weightx = 1;
                g.fill = GridBagConstraints.HORIZONTAL;
                g.insets = new Insets(3, 0, 3, 0);
                super.addImpl(c, g, index);
            }
        };
        p.setOpaque(false);
        return p;
    }

    private static JPanel atas(JPanel isi) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(isi, BorderLayout.NORTH);
        return p;
    }

    private static void gaya(JComponent c) {
        c.setFont(Ui.font(Font.PLAIN, 12));
        c.setBackground(Color.WHITE);
        c.setPreferredSize(new Dimension(0, 32));
        if (c instanceof JTextField) {
            c.setBorder(BorderFactory.createCompoundBorder(
                new Ui.Round(new Color(0xCBD5E1)),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
            ));
        }
    }

    private static void dengar(JTextField f, Runnable r) {
        f.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { r.run(); }
            public void removeUpdate(DocumentEvent e) { r.run(); }
            public void changedUpdate(DocumentEvent e) { r.run(); }
        });
    }

    private static class CartRow {
        final int hidanganId;
        final String nama;
        final double harga;
        final boolean promo;
        int qty = 1;
        CartRow(int hidanganId, String nama, double harga, boolean promo) {
            this.hidanganId = hidanganId;
            this.nama = nama;
            this.harga = harga;
            this.promo = promo;
        }
    }
}