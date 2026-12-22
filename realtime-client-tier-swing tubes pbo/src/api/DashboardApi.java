package api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import model.DashboardSummary;
import model.TransaksiItem;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DashboardApi {

    public JsonElement getSummary() throws IOException {
        return ApiClient.get("/dashboard.php");
    }

    public DashboardSummary fetchDashboardSummary() throws IOException {
        JsonElement response = getSummary();
        JsonObject data = extractDataObject(response);

        int totalTransaksi = getInt(
            data,
            "total_transaksi_hari_ini",
            getInt(data, "total_transaksi", 0)
        );
        double totalPendapatan = getDouble(
            data,
            "total_pendapatan_hari_ini",
            getDouble(data, "total_pendapatan", 0.0)
        );
        int totalStok = getInt(
            data,
            "total_stok",
            getInt(data, "total_stock", 0)
        );

        List<TransaksiItem> riwayat = new ArrayList<>();
        JsonArray riwayatArr = extractRiwayatArray(data);
        if (riwayatArr != null) {
            for (JsonElement el : riwayatArr) {
                if (!el.isJsonObject()) {
                    continue;
                }
                JsonObject r = el.getAsJsonObject();

                String noTransaksi = getString(
                    r,
                    "no_transaksi",
                    getString(r, "kode_transaksi", getString(r, "kode", "-"))
                );
                String metodeBayar = getString(
                    r,
                    "metode",
                    getString(r, "metode_pembayaran", "Tunai")
                );
                double totalBayar = getDouble(
                    r,
                    "total",
                    getDouble(r, "total_bayar", getDouble(r, "grand_total", 0.0))
                );

                riwayat.add(new TransaksiItem(noTransaksi, metodeBayar, totalBayar));
            }
        }

        return new DashboardSummary(totalTransaksi, totalPendapatan, totalStok, riwayat);
    }

    private JsonObject extractDataObject(JsonElement response) {
        if (response == null || response.isJsonNull() || !response.isJsonObject()) {
            return new JsonObject();
        }
        JsonObject root = response.getAsJsonObject();
        if (root.has("data") && root.get("data").isJsonObject()) {
            return root.getAsJsonObject("data");
        }
        if (root.has("summary") && root.get("summary").isJsonObject()) {
            return root.getAsJsonObject("summary");
        }
        return root;
    }

    private JsonArray extractRiwayatArray(JsonObject data) {
        for (String key : new String[]{"riwayat", "transactions", "transaksi", "items"}) {
            if (data.has(key) && data.get(key).isJsonArray()) {
                return data.getAsJsonArray(key);
            }
        }
        return null;
    }

    private String getString(JsonObject obj, String key, String fallback) {
        if (!obj.has(key) || obj.get(key).isJsonNull()) {
            return fallback;
        }
        return obj.get(key).getAsString();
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