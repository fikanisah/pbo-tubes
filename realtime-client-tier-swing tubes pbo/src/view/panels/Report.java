package view.panels;

import api.ApiClient;
import com.google.gson.*;

import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.swing.*;
import javax.swing.table.*;

public class Report extends JPanel {

    private final JTextField search = new JTextField();
    private final JTextField date = new JTextField(10);

    private final JLabel status =
            new JLabel("Memuat data...");

    private final DefaultTableModel model =
            new DefaultTableModel(
                new String[]{
                    "No transaksi",
                    "Tanggal",
                    "Penyajian",
                    "Metode",
                    "Total",
                    "Bayar",
                    "Kembalian",
                    "Struk"
                }, 0
            ) {
                @Override
                public boolean isCellEditable(int r, int c) {
                    return c == 7;
                }
            };

    private final JTable table = new JTable(model);

    private JsonArray rows = new JsonArray();

    private LocalDate selectedDate = null;

    private String activeQuery = "";
    private String activeDate = "";

    private boolean loading = false;

    private final javax.swing.Timer timer;

    private final Color blue = new Color(37, 99, 235);

    public Report() {

        setLayout(new BorderLayout(12, 12));
        setBackground(new Color(245, 246, 248));

        setBorder(
            BorderFactory.createEmptyBorder(20, 22, 20, 22)
        );

        // =========================
        // HEADER REPORT
        // =========================

        JPanel top = new JPanel(new BorderLayout(10, 12));
        top.setOpaque(false);

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);

        JPanel titles = new JPanel(new GridLayout(2, 1));
        titles.setOpaque(false);

        JLabel title =
                new JLabel("RIWAYAT TRANSAKSI & LAPORAN");

        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setForeground(new Color(30, 41, 59));

        JLabel subtitle =
                new JLabel("Transaksi masuk secara langsung");

        subtitle.setForeground(new Color(100, 116, 139));

        titles.add(title);
        titles.add(subtitle);

        heading.add(titles, BorderLayout.WEST);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 8, 0));

        actions.setOpaque(false);

        status.setForeground(new Color(21, 128, 61));

        JButton csv = new JButton("Unduh CSV");
        styleButton(csv);

        actions.add(status);
        actions.add(csv);

        heading.add(actions, BorderLayout.EAST);

        top.add(heading, BorderLayout.NORTH);

        // =========================
        // PENCARIAN DAN KALENDER
        // =========================

        JPanel filters = new JPanel(new BorderLayout(8, 0));
        filters.setOpaque(false);

        search.setToolTipText(
            "Cari nomor transaksi, penyajian, atau metode"
        );

        search.setPreferredSize(new Dimension(200, 34));

        date.setEditable(false);
        date.setToolTipText("Pilih tanggal melalui kalender");

        JButton kalender = new JButton("Kalender");
        JButton find = new JButton("Cari");
        JButton reset = new JButton("Reset");

        styleButton(find);

        JPanel right = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 6, 0));

        right.setOpaque(false);

        right.add(new JLabel("Tanggal:"));
        right.add(date);
        right.add(kalender);
        right.add(find);
        right.add(reset);

        filters.add(search, BorderLayout.CENTER);
        filters.add(right, BorderLayout.EAST);

        top.add(filters, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);

        // =========================
        // TABEL REPORT
        // =========================

        table.setRowHeight(38);
        table.setFont(new Font("Arial", Font.PLAIN, 13));

        table.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        table.getTableHeader().setReorderingAllowed(false);

        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        table.getColumnModel().getColumn(0)
             .setPreferredWidth(185);

        table.getColumnModel().getColumn(1)
             .setPreferredWidth(145);

        table.getColumnModel().getColumn(7)
             .setPreferredWidth(60);

        // Tombol Lihat Struk
        table.getColumnModel().getColumn(7)
             .setCellRenderer((t, v, sel, focus, r, c) -> {
                 JButton button = new JButton("Lihat");
                 return button;
             });

        table.getColumnModel().getColumn(7)
             .setCellEditor(
                new DefaultCellEditor(new JCheckBox()) {

            private final JButton button =
                    new JButton("Lihat");

            private int row;

            {
                button.addActionListener(e -> {
                    fireEditingStopped();
                    detail(row);
                });
            }

            @Override
            public Component getTableCellEditorComponent(
                    JTable t, Object v, boolean sel,
                    int r, int c) {

                row = t.convertRowIndexToModel(r);
                return button;
            }

            @Override
            public Object getCellEditorValue() {
                return "Lihat";
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // =========================
        // EVENT TOMBOL
        // =========================

        find.addActionListener(e -> applyFilter());

        search.addActionListener(e -> applyFilter());

        kalender.addActionListener(e -> bukaKalender(kalender));

        reset.addActionListener(e -> {
            search.setText("");
            date.setText("");
            selectedDate = null;
            applyFilter();
        });

        csv.addActionListener(e -> exportCsv());

        // Update otomatis setiap 5 detik
        timer = new javax.swing.Timer(5000, e -> {
            if (isShowing()) {
                refreshData();
            }
        });

        timer.start();
        refreshData();
    }

    private void styleButton(JButton button) {
        button.setBackground(blue);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
    }

    // =========================
    // FILTER PENCARIAN
    // =========================

    private void applyFilter() {

        activeQuery = search.getText().trim();

        activeDate = selectedDate != null
                ? selectedDate.toString()
                : "";

        refreshData();
    }

    // =========================
    // KALENDER
    // =========================

    private void bukaKalender(Component tombol) {

        JPopupMenu popup = new JPopupMenu();

        JPanel panel = new JPanel(new BorderLayout(5, 8));

        panel.setBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        YearMonth bulan = YearMonth.from(
            selectedDate != null
                ? selectedDate
                : LocalDate.now()
        );

        tampilkanKalender(panel, popup, bulan);

        popup.add(panel);
        popup.show(tombol, 0, tombol.getHeight());
    }

    private void tampilkanKalender(
            JPanel panel,
            JPopupMenu popup,
            YearMonth bulan) {

        panel.removeAll();

        JPanel header = new JPanel(new BorderLayout(5, 0));

        JButton sebelumnya = new JButton("<");
        JButton berikutnya = new JButton(">");

        JLabel judul = new JLabel(
            bulan.format(
                DateTimeFormatter.ofPattern(
                    "MMMM yyyy",
                    Locale.forLanguageTag("id-ID")
                )
            ),
            SwingConstants.CENTER
        );

        judul.setFont(new Font("Arial", Font.BOLD, 14));

        header.add(sebelumnya, BorderLayout.WEST);
        header.add(judul, BorderLayout.CENTER);
        header.add(berikutnya, BorderLayout.EAST);

        panel.add(header, BorderLayout.NORTH);

        JPanel hari = new JPanel(
            new GridLayout(0, 7, 3, 3)
        );

        String[] namaHari = {
            "Sen", "Sel", "Rab", "Kam",
            "Jum", "Sab", "Min"
        };

        for (String nama : namaHari) {
            hari.add(new JLabel(nama, SwingConstants.CENTER));
        }

        int awalHari = bulan.atDay(1)
            .getDayOfWeek().getValue() - 1;

        for (int i = 0; i < awalHari; i++) {
            hari.add(new JLabel(""));
        }

        for (int i = 1; i <= bulan.lengthOfMonth(); i++) {

            final LocalDate tanggalPilihan = bulan.atDay(i);

            JButton btnTanggal =
                    new JButton(String.valueOf(i));

            btnTanggal.setMargin(new Insets(5, 5, 5, 5));

            if (tanggalPilihan.equals(selectedDate)) {
                styleButton(btnTanggal);
            }

            btnTanggal.addActionListener(e -> {

                selectedDate = tanggalPilihan;

                date.setText(
                    selectedDate.format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy")
                    )
                );

                popup.setVisible(false);
                applyFilter();
            });

            hari.add(btnTanggal);
        }

        panel.add(hari, BorderLayout.CENTER);

        sebelumnya.addActionListener(e ->
            tampilkanKalender(
                panel, popup, bulan.minusMonths(1)
            )
        );

        berikutnya.addActionListener(e ->
            tampilkanKalender(
                panel, popup, bulan.plusMonths(1)
            )
        );

        panel.revalidate();
        panel.repaint();
        popup.pack();
    }

    // =========================
    // FORMAT DATA
    // =========================

    private static String enc(String s) {
        return java.net.URLEncoder.encode(
            s, StandardCharsets.UTF_8
        );
    }

    private static String val(JsonObject o, String k) {

        return o.has(k) && !o.get(k).isJsonNull()
                ? o.get(k).getAsString()
                : "";
    }

    private static String money(String s) {

        try {
            return "Rp " + NumberFormat
                .getNumberInstance(
                    Locale.forLanguageTag("id-ID")
                )
                .format(Math.round(Double.parseDouble(s)));

        } catch (Exception ex) {
            return "Rp 0";
        }
    }

    private static String tanggal(String s) {

        try {
            return LocalDate.parse(s).format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy")
            );

        } catch (Exception ex) {
            return s;
        }
    }

    private static String waktu(String s) {
        return s.length() >= 5 ? s.substring(0, 5) : s;
    }

    // =========================
    // AMBIL DATA DATABASE
    // =========================

    public void refreshData() {

        if (loading) {
            return;
        }

        loading = true;

        String q = activeQuery;
        String d = activeDate;

        new SwingWorker<JsonArray, Void>() {

            @Override
            protected JsonArray doInBackground()
                    throws Exception {

                JsonElement response = ApiClient.get(
                    "/laporan.php?q=" + enc(q)
                    + "&tanggal=" + enc(d)
                );

                return response.getAsJsonObject()
                               .getAsJsonArray("data");
            }

            @Override
            protected void done() {

                loading = false;

                if (!q.equals(activeQuery)
                        || !d.equals(activeDate)) {

                    refreshData();
                    return;
                }

                try {
                    JsonArray result = get();

                    if (!result.equals(rows)
                            || model.getRowCount() == 0) {

                        rows = result;
                        model.setRowCount(0);

                        for (JsonElement el : rows) {

                            JsonObject o =
                                    el.getAsJsonObject();

                            model.addRow(new Object[]{
                                val(o, "no_transaksi"),

                                tanggal(val(o, "tanggal"))
                                + " "
                                + waktu(val(o, "waktu")),

                                val(o, "penyajian"),
                                val(o, "metode"),

                                money(val(o, "total_bayar")),
                                money(val(o, "uang_bayar")),
                                money(val(o, "uang_kembali")),

                                "Lihat"
                            });
                        }
                    }

                    status.setText("Realtime terhubung");
                    status.setForeground(
                        new Color(21, 128, 61)
                    );

                } catch (Exception ex) {

                    status.setText("Gagal terhubung");
                    status.setForeground(Color.RED);

                    System.err.println(
                        "Report: " + ex.getMessage()
                    );
                }
            }

        }.execute();
    }

    // =========================
    // DETAIL STRUK TRANSAKSI
    // =========================

    private void detail(int row) {

        if (row < 0 || row >= rows.size()) {
            return;
        }

        JsonObject o = rows.get(row).getAsJsonObject();
        String id = val(o, "id");

        new SwingWorker<JsonArray, Void>() {

            @Override
            protected JsonArray doInBackground()
                    throws Exception {

                return ApiClient.get(
                    "/laporan.php?id=" + enc(id)
                ).getAsJsonObject().getAsJsonArray("data");
            }

            @Override
            protected void done() {

                try {
                    StringBuilder b = new StringBuilder();

                    b.append("          OKSIGEN COFFEE\n");
                    b.append("            STRUK PEMBAYARAN\n");
                    b.append("--------------------------------------\n");

                    b.append("No transaksi : ")
                     .append(val(o, "no_transaksi"))
                     .append("\n");

                    b.append("Tanggal      : ")
                     .append(tanggal(val(o, "tanggal")))
                     .append(" ")
                     .append(waktu(val(o, "waktu")))
                     .append("\n");

                    b.append("Penyajian    : ")
                     .append(val(o, "penyajian"))
                     .append("\n");

                    b.append("Metode       : ")
                     .append(val(o, "metode"))
                     .append("\n");

                    b.append("--------------------------------------\n");
                    b.append("DETAIL PESANAN\n\n");

                    JsonArray detail = get();

                    if (detail.size() == 0) {
                        b.append("Tidak ada detail pesanan.\n");
                    }

                    for (JsonElement el : detail) {

                        JsonObject item =
                                el.getAsJsonObject();

                        b.append(val(item, "nama_hidangan"))
                         .append("\n");

                        b.append("  ")
                         .append(val(item, "qty"))
                         .append(" x ")
                         .append(money(val(item, "harga_jual")))
                         .append(" = ")
                         .append(money(val(item, "sub_total")))
                         .append("\n\n");
                    }

                    b.append("--------------------------------------\n");

                    b.append("Subtotal : ")
                     .append(money(val(o, "total_transaksi")))
                     .append("\n");

                    b.append("Layanan  : ")
                     .append(money(val(o, "total_biaya_layanan")))
                     .append("\n");

                    b.append("Pajak    : ")
                     .append(money(val(o, "total_pajak_restoran")))
                     .append("\n");

                    b.append("Total    : ")
                     .append(money(val(o, "total_bayar")))
                     .append("\n");

                    b.append("Bayar    : ")
                     .append(money(val(o, "uang_bayar")))
                     .append("\n");

                    b.append("Kembali  : ")
                     .append(money(val(o, "uang_kembali")))
                     .append("\n");

                    b.append("--------------------------------------\n");
                    b.append("       Terima kasih!\n");

                    JTextArea area =
                            new JTextArea(b.toString(), 22, 42);

                    area.setEditable(false);
                    area.setCaretPosition(0);

                    area.setFont(
                        new Font("Monospaced", Font.PLAIN, 14)
                    );

                    JOptionPane.showMessageDialog(
                        Report.this,
                        new JScrollPane(area),
                        "Detail Struk Transaksi",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(
                        Report.this,
                        "Gagal memuat detail struk."
                    );
                }
            }

        }.execute();
    }

    // =========================
    // UNDUH CSV
    // =========================

    private String csvCell(String s) {

        if (!s.isEmpty()
                && "=+-@\t\r".indexOf(s.charAt(0)) >= 0) {

            s = "'" + s;
        }

        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    private void exportCsv() {

        JFileChooser chooser = new JFileChooser();

        chooser.setSelectedFile(
            new File("laporan-transaksi.csv")
        );

        if (chooser.showSaveDialog(this)
                != JFileChooser.APPROVE_OPTION) {

            return;
        }

        File f = chooser.getSelectedFile();

        if (!f.getName().toLowerCase(Locale.ROOT).endsWith(".csv")) {
            f = new File(f.getAbsolutePath() + ".csv");
        }

        if (f.exists()
                && JOptionPane.showConfirmDialog(
                    this,
                    "Timpa file?",
                    "CSV",
                    JOptionPane.YES_NO_OPTION
                ) != JOptionPane.YES_OPTION) {

            return;
        }

        try (BufferedWriter w = new BufferedWriter(
                new OutputStreamWriter(
                    new FileOutputStream(f),
                    StandardCharsets.UTF_8
                ))) {

            w.write(
                "\uFEFFNo transaksi,Tanggal,Waktu,"
                + "Penyajian,Metode,Total,Bayar,Kembalian"
            );

            w.newLine();

            String[] keys = {
                "no_transaksi",
                "tanggal",
                "waktu",
                "penyajian",
                "metode",
                "total_bayar",
                "uang_bayar",
                "uang_kembali"
            };

            for (JsonElement el : rows) {

                JsonObject o = el.getAsJsonObject();

                for (int i = 0; i < keys.length; i++) {

                    if (i > 0) {
                        w.write(",");
                    }

                    w.write(csvCell(val(o, keys[i])));
                }

                w.newLine();
            }

            JOptionPane.showMessageDialog(
                this,
                "CSV berhasil disimpan."
            );

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal menyimpan CSV: " + ex.getMessage()
            );
        }
    }
}