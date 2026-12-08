package controller;

import api.DashboardApi;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import java.io.IOException;

public class DashboardController {

    private final DashboardApi dashboardApi = new DashboardApi();

    public JsonObject ambilRingkasan() {
        try {
            JsonElement response = dashboardApi.getSummary();

            if (response != null && response.isJsonObject()) {
                JsonObject hasil = response.getAsJsonObject();

                if (hasil.has("summary")) {
                    return hasil.getAsJsonObject("summary");
                }
            }

            return null;

        } catch (IOException e) {
            System.out.println("Gagal mengambil data dashboard: " + e.getMessage());
            return null;
        }
    }

    public void tampilkanRingkasan() {
        JsonObject data = ambilRingkasan();

        if (data == null) {
            System.out.println("Data dashboard gagal dimuat.");
            return;
        }

        System.out.println("=== DASHBOARD OXYGEN COFFEE ===");
        System.out.println("Total transaksi: " + data.get("total_transaksi").getAsString());
        System.out.println("Total pendapatan: Rp " + data.get("total_pendapatan").getAsString());
        System.out.println("Total hidangan: " + data.get("total_hidangan").getAsString());
        System.out.println("Total pengguna: " + data.get("total_user").getAsString());
    }

    public void hitungPendapatan(double[] transaksi) {
        double total = 0;

        for (double nilai : transaksi) {
            total += nilai;
        }

        System.out.println("Total pendapatan: Rp " + total);
    }
}
