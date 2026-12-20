package api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import model.TransaksiItem;

public class TransaksiApiClient {
    private final TransaksiApi transaksiApi;

    public TransaksiApiClient() {
        this(new TransaksiApi());
    }

    public TransaksiApiClient(TransaksiApi transaksiApi) {
        this.transaksiApi = transaksiApi;
    }

    public List<TransaksiItem> getDaftarTransaksi() throws IOException {
        JsonElement root = transaksiApi.getAll();
        return parseTransaksiList(root);
    }

    private List<TransaksiItem> parseTransaksiList(JsonElement root) {
        List<TransaksiItem> hasil = new ArrayList<>();
        if (root == null || root.isJsonNull()) {
            return hasil;
        }

        JsonArray array = extractArray(root);
        if (array == null) {
            return hasil;
        }

        for (JsonElement elem : array) {
            if (!elem.isJsonObject()) continue;
            JsonObject obj = elem.getAsJsonObject();

            String noTransaksi = getStringOrDefault(obj, "no_transaksi", "");
            String metodeBayar = getStringOrDefault(obj, "metode_bayar", "");
            double totalBayar = getDoubleOrDefault(obj, "total_bayar", 0.0);

            hasil.add(new TransaksiItem(noTransaksi, metodeBayar, totalBayar));
        }

        return hasil;
    }

    private JsonArray extractArray(JsonElement root) {
        if (root.isJsonArray()) {
            return root.getAsJsonArray();
        }
        if (root.isJsonObject()) {
            JsonObject obj = root.getAsJsonObject();
            if (obj.has("data") && obj.get("data").isJsonArray()) {
                return obj.getAsJsonArray("data");
            }
            if (obj.has("transaksi") && obj.get("transaksi").isJsonArray()) {
                return obj.getAsJsonArray("transaksi");
            }
        }
        return null;
    }

    private String getStringOrDefault(JsonObject obj, String key, String fallback) {
        if (!obj.has(key) || obj.get(key).isJsonNull()) return fallback;
        return obj.get(key).getAsString();
    }

    private double getDoubleOrDefault(JsonObject obj, String key, double fallback) {
        if (!obj.has(key) || obj.get(key).isJsonNull()) return fallback;
        try {
            return obj.get(key).getAsDouble();
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}