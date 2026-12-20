package view.panels;

import api.DashboardApi;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

public class Dashboard extends JPanel {

    private final JLabel transaksiLabel = new JLabel("Memuat...");
    private final JLabel pendapatanLabel = new JLabel("Memuat...");
    private final JLabel hidanganLabel = new JLabel("Memuat...");
    private final JLabel userLabel = new JLabel("Memuat...");
    private final JButton refreshButton = new JButton("Refresh");

    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));

    public Dashboard() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(new Color(248, 249, 250));

        rupiahFormat.setMaximumFractionDigits(0);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCards(), BorderLayout.CENTER);

        refreshButton.addActionListener(e -> refreshData());
        ambilDataDashboard();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(10, 0));
        header.setOpaque(false);

        JLabel title = new JLabel("DASHBOARD OKSIGEN COFFEE");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        header.add(title, BorderLayout.WEST);

        refreshButton.setFocusPainted(false);
        header.add(refreshButton, BorderLayout.EAST);

        return header;
    }

    private JPanel buildCards() {
        JPanel cards = new JPanel(new GridLayout(2, 2, 15, 15));
        cards.setOpaque(false);

        cards.add(buatCard("Total Transaksi", transaksiLabel));
        cards.add(buatCard("Total Pendapatan", pendapatanLabel));
        cards.add(buatCard("Total Hidangan", hidanganLabel));
        cards.add(buatCard("Total Pengguna", userLabel));

        return cards;
    }

    private JPanel buatCard(String judul, JLabel nilai) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel lblJudul = new JLabel(judul);
        lblJudul.setFont(new Font("Arial", Font.PLAIN, 14));
        lblJudul.setForeground(new Color(100, 100, 100));

        nilai.setFont(new Font("Arial", Font.BOLD, 28));
        nilai.setForeground(new Color(33, 37, 41));

        panel.add(lblJudul, BorderLayout.NORTH);
        panel.add(nilai, BorderLayout.CENTER);
        return panel;
    }

    public void refreshData() {
        ambilDataDashboard();
    }

    private void ambilDataDashboard() {
        refreshButton.setEnabled(false);

        SwingWorker<JsonObject, Void> worker = new SwingWorker<JsonObject, Void>() {
            @Override
            protected JsonObject doInBackground() throws Exception {
                DashboardApi api = new DashboardApi();
                JsonElement response = api.getSummary();

                if (response == null || response.isJsonNull() || !response.isJsonObject()) {
                    throw new Exception("Respons API kosong atau tidak valid");
                }

                JsonObject hasil = response.getAsJsonObject();
                if (hasil.has("data") && hasil.get("data").isJsonObject()) {
                    return hasil.getAsJsonObject("data");
                }
                if (hasil.has("summary") && hasil.get("summary").isJsonObject()) {
                    return hasil.getAsJsonObject("summary");
                }
                if (hasil.has("total_transaksi_hari_ini") || hasil.has("total_transaksi")
                        || hasil.has("total_pendapatan_hari_ini") || hasil.has("total_pendapatan")
                        || hasil.has("total_hidangan") || hasil.has("total_user")) {
                    return hasil;
                }

                throw new Exception("Data dashboard tidak ditemukan");
            }

            @Override
            protected void done() {
                refreshButton.setEnabled(true);
                try {
                    JsonObject data = get();
                    if (data == null || data.isJsonNull()) {
                        setEmptyState();
                        return;
                    }

                    int transaksi = getInt(data, "total_transaksi_hari_ini",
                        getInt(data, "total_transaksi", 0));
                    double pendapatan = getDouble(data, "total_pendapatan_hari_ini",
                        getDouble(data, "total_pendapatan", 0));
                    int hidangan = getInt(data, "total_hidangan", 0);
                    int hidanganAktif = getInt(data, "total_hidangan_aktif", hidangan);

                    transaksiLabel.setText(String.valueOf(transaksi));
                    pendapatanLabel.setText(rupiahFormat.format(pendapatan));
                    hidanganLabel.setText(hidanganAktif + " / " + hidangan);

                    if (data.has("total_user") && !data.get("total_user").isJsonNull()) {
                        userLabel.setText(data.get("total_user").getAsString());
                    } else if (data.has("total_pengguna") && !data.get("total_pengguna").isJsonNull()) {
                        userLabel.setText(data.get("total_pengguna").getAsString());
                    } else {
                        userLabel.setText("-");
                    }
                } catch (Exception e) {
                    setEmptyState();
                    JOptionPane.showMessageDialog(
                        Dashboard.this,
                        "Gagal mengambil data dashboard:\n" + unwrapMessage(e),
                        "Kesalahan API",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private void setEmptyState() {
        transaksiLabel.setText("0");
        pendapatanLabel.setText(rupiahFormat.format(0));
        hidanganLabel.setText("0");
        userLabel.setText("-");
    }

    private String unwrapMessage(Throwable t) {
        Throwable cur = t;
        while (cur.getCause() != null && (cur.getMessage() == null || cur instanceof java.util.concurrent.ExecutionException)) {
            cur = cur.getCause();
        }
        return cur.getMessage() != null ? cur.getMessage() : cur.toString();
    }

    private int getInt(JsonObject obj, String key, int fallback) {
        if (!obj.has(key) || obj.get(key).isJsonNull()) {
            return fallback;
        }
        try {
            return obj.get(key).getAsInt();
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private double getDouble(JsonObject obj, String key, double fallback) {
        if (!obj.has(key) || obj.get(key).isJsonNull()) {
            return fallback;
        }
        try {
            return obj.get(key).getAsDouble();
        } catch (Exception ignored) {
            return fallback;
        }
    }
}
