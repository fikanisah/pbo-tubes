package view.panels;

import api.DashboardApi;
import com.google.gson.JsonObject;
import javax.swing.*;
import java.awt.*;

public class Dashboard extends JPanel {

    private final JLabel transaksiLabel = new JLabel("Memuat...");
    private final JLabel pendapatanLabel = new JLabel("Memuat...");
    private final JLabel hidanganLabel = new JLabel("Memuat...");
    private final JLabel userLabel = new JLabel("Memuat...");

    public Dashboard() {
        System.out.println("DASHBOARD TERPANGGIL");
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("DASHBOARD OKSIGEN COFFEE");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(2, 2, 15, 15));

        cards.add(buatCard("Total Transaksi", transaksiLabel));
        cards.add(buatCard("Total Pendapatan", pendapatanLabel));
        cards.add(buatCard("Total Hidangan", hidanganLabel));
        cards.add(buatCard("Total Pengguna", userLabel));

        add(cards, BorderLayout.CENTER);

        ambilDataDashboard();
    }

    private JPanel buatCard(String judul, JLabel nilai) {
        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel label = new JLabel(judul);
        label.setFont(new Font("Arial", Font.BOLD, 16));

        nilai.setFont(new Font("Arial", Font.BOLD, 22));

        panel.add(label, BorderLayout.NORTH);
        panel.add(nilai, BorderLayout.CENTER);

        return panel;
    }

    private void ambilDataDashboard() {
        SwingWorker<JsonObject, Void> worker =
            new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground() throws Exception {
                DashboardApi api = new DashboardApi();
                var response = api.getSummary();

                if (response == null || !response.isJsonObject()) {
                    throw new Exception("Respons API kosong atau tidak valid");
                }

                JsonObject hasil = response.getAsJsonObject();

                if (!hasil.has("summary") || !hasil.get("summary").isJsonObject()) {
                    throw new Exception("Data summary tidak ditemukan");
                }

                return hasil.getAsJsonObject("summary");
            }

            @Override
            protected void done() {
                try {
                    JsonObject data = get();

                    transaksiLabel.setText(
                        data.get("total_transaksi").getAsString()
                    );

                    pendapatanLabel.setText(
                        "Rp " + data.get("total_pendapatan").getAsString()
                    );

                    hidanganLabel.setText(
                        data.get("total_hidangan").getAsString()
                    );

                    userLabel.setText(
                        data.get("total_user").getAsString()
                    );

                } catch (Exception e) {
                    transaksiLabel.setText("Gagal");
                    pendapatanLabel.setText("Gagal");
                    hidanganLabel.setText("Gagal");
                    userLabel.setText("Gagal");

                    JOptionPane.showMessageDialog(
                        Dashboard.this,
                        "Gagal mengambil data dashboard:\n" + e.getMessage(),
                        "Kesalahan API",
                        JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }
}
