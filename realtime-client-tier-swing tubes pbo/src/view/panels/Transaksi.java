package view.panels;

import api.ApiClient;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import javax.swing.*;
import java.io.IOException;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

public class Transaksi extends JPanel {

    private static final String ROUTE_TRANSAKSI = "/transaksi.php";

    private static final String[] CANDIDATE_POST_ROUTES = {
        "/transaksi.php",
        "/transaksi/store.php",
        "/transaksi/create.php"
    };

    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> statusFilter = new JComboBox<>(new String[]{
        "Semua", "Lunas", "Pending", "Batal"
    });
    private final JButton refreshButton = new JButton("Refresh");
    private final JButton tambahButton = new JButton("Tambah Transaksi");
    private final JLabel totalLabel = new JLabel("Total Tampil: Rp 0");

    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    public Transaksi() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(248, 249, 250));

        rupiahFormat.setMaximumFractionDigits(0);

        String[] columns = {"ID", "Kode", "Tanggal", "Kasir", "Metode", "Status", "Total"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(buildTopBar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> refreshData());
        statusFilter.addActionListener(e -> refreshData());
        searchField.addActionListener(e -> refreshData());
        tambahButton.addActionListener(e -> bukaDialogTambahTransaksi());

        refreshData();
    }

    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setOpaque(false);

        JLabel title = new JLabel("TRANSAKSI OKSIGEN COFFEE");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        top.add(title, BorderLayout.WEST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);
        controls.add(new JLabel("Cari:"));
        controls.add(searchField);
        controls.add(new JLabel("Status:"));
        controls.add(statusFilter);
        controls.add(refreshButton);
        controls.add(tambahButton);

        top.add(controls, BorderLayout.EAST);
        return top;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(6, 4, 0, 4));

        totalLabel.setFont(new Font("Arial", Font.BOLD, 15));
        footer.add(totalLabel, BorderLayout.EAST);
        return footer;
    }

    public void refreshData() {
        muatTransaksi();
    }

    private void muatTransaksi() {
        refreshButton.setEnabled(false);

        final String keyword = searchField.getText().trim().toLowerCase(Locale.ROOT);
        final String selectedStatus = (String) statusFilter.getSelectedItem();

        SwingWorker<JsonArray, Void> worker = new SwingWorker<JsonArray, Void>() {
            @Override
            protected JsonArray doInBackground() throws Exception {
                JsonElement response = ApiClient.get(ROUTE_TRANSAKSI);
                JsonArray extracted = extractTransactions(response);
                if (extracted == null) {
                    throw new Exception("Respons transaksi kosong atau tidak valid");
                }
                return extracted;
            }

            @Override
            protected void done() {
                refreshButton.setEnabled(true);
                try {
                    JsonArray items = get();
                    tableModel.setRowCount(0);
                    double grandTotal = 0;

                    for (JsonElement el : items) {
                        if (!el.isJsonObject()) continue;
                        JsonObject row = el.getAsJsonObject();

                        String id = getString(row, "id", "-");
                        String kode = getString(row, "kode_transaksi",
                            getString(row, "kode", getString(row, "no_transaksi", "-")));
                        String tanggal = getString(row, "tanggal",
                            getString(row, "created_at", getString(row, "waktu", "-")));
                        String kasir = getString(row, "kasir",
                            getString(row, "nama_kasir", getString(row, "user", "-")));
                        String metode = getString(row, "metode_pembayaran",
                            getString(row, "metode", "Cash"));
                        String status = getString(row, "status", "Lunas");
                        double total = getDouble(row, "total",
                            getDouble(row, "total_harga", getDouble(row, "grand_total", 0)));

                        if (selectedStatus != null && !"Semua".equalsIgnoreCase(selectedStatus)) {
                            if (!status.equalsIgnoreCase(selectedStatus)) continue;
                        }

                        if (!keyword.isEmpty()) {
                            String hay = (id + " " + kode + " " + kasir + " " + metode + " " + status)
                                .toLowerCase(Locale.ROOT);
                            if (!hay.contains(keyword)) continue;
                        }

                        tableModel.addRow(new Object[]{
                            id, kode, tanggal, kasir, metode, status, rupiahFormat.format(total)
                        });
                        grandTotal += total;
                    }

                    totalLabel.setText("Total Tampil: " + rupiahFormat.format(grandTotal));
                } catch (Exception e) {
                    e.printStackTrace();
                    tableModel.setRowCount(0);
                    totalLabel.setText("Total Tampil: " + rupiahFormat.format(0));
                    JOptionPane.showMessageDialog(
                        Transaksi.this,
                        "Gagal memuat transaksi:\n" + unwrapMessage(e),
                        "Kesalahan API",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private JsonArray extractTransactions(JsonElement response) {
        if (response == null || response.isJsonNull()) {
            return null;
        }
        if (response.isJsonArray()) {
            return response.getAsJsonArray();
        }
        if (!response.isJsonObject()) {
            return null;
        }

        JsonObject root = response.getAsJsonObject();

        if (root.has("status") && "error".equalsIgnoreCase(getString(root, "status", ""))) {
            throw new IllegalStateException(getString(root, "message", "Endpoint mengembalikan status error"));
        }

        if (root.has("data")) {
            JsonElement dataEl = root.get("data");
            if (dataEl.isJsonArray()) {
                return dataEl.getAsJsonArray();
            }
            if (dataEl.isJsonObject()) {
                JsonObject dataObj = dataEl.getAsJsonObject();
                for (String key : new String[]{"items", "transaksi", "transactions", "rows", "data"}) {
                    if (dataObj.has(key) && dataObj.get(key).isJsonArray()) {
                        return dataObj.getAsJsonArray(key);
                    }
                }
            }
        }

        for (String key : new String[]{"transaksi", "transactions", "items", "rows"}) {
            if (root.has(key) && root.get(key).isJsonArray()) {
                return root.getAsJsonArray(key);
            }
        }

        return new JsonArray();
    }

    private void bukaDialogTambahTransaksi() {
        JTextField kodeField = new JTextField();
        JTextField totalField = new JTextField();
        JComboBox<String> metodeBox = new JComboBox<>(new String[]{"Cash", "QRIS", "Transfer"});

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Kode Transaksi:"));
        form.add(kodeField);
        form.add(new JLabel("Total (Rp):"));
        form.add(totalField);
        form.add(new JLabel("Metode:"));
        form.add(metodeBox);

        int res = JOptionPane.showConfirmDialog(
            this, form, "Tambah Transaksi", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (res != JOptionPane.OK_OPTION) return;

        String kode = kodeField.getText().trim();
        if (kode.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kode transaksi wajib diisi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double total = Double.parseDouble(totalField.getText().trim());
            JsonObject payload = new JsonObject();
            payload.addProperty("kode_transaksi", kode);
            payload.addProperty("total", total);
            payload.addProperty("metode_pembayaran", (String) metodeBox.getSelectedItem());

            final String jsonBody = payload.toString();

            SwingWorker<Void, Void> poster = new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    IOException lastError = null;
                    for (String route : CANDIDATE_POST_ROUTES) {
                        try {
                            ApiClient.post(route, jsonBody);
                            return null;
                        } catch (IOException ex) {
                            lastError = ex;
                            String msg = ex.getMessage();
                            if (msg == null || !msg.contains("HTTP 404")) {
                                throw ex;
                            }
                        }
                    }
                    if (lastError != null) {
                        throw lastError;
                    }
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        refreshData();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(
                            Transaksi.this,
                            "Gagal menyimpan transaksi:\n" + unwrapMessage(ex),
                            "Kesalahan API",
                            JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            };
            poster.execute();
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Format total harus berupa angka.", "Validasi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String unwrapMessage(Throwable t) {
        Throwable cur = t;
        while (cur.getCause() != null && (cur.getMessage() == null || cur instanceof java.util.concurrent.ExecutionException)) {
            cur = cur.getCause();
        }
        return cur.getMessage() != null ? cur.getMessage() : cur.toString();
    }

    private String getString(JsonObject obj, String key, String fallback) {
        if (!obj.has(key) || obj.get(key).isJsonNull()) return fallback;
        return obj.get(key).getAsString();
    }

    private double getDouble(JsonObject obj, String key, double fallback) {
        if (!obj.has(key) || obj.get(key).isJsonNull()) return fallback;
        try {
            return obj.get(key).getAsDouble();
        } catch (Exception ignored) {
            return fallback;
        }
    }
}
