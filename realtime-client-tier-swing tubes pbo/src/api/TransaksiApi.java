package api;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import model.CartItem;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TransaksiApi {

    public JsonElement getAll() throws IOException {
        return ApiClient.get("/transaksi.php");
    }

    public JsonElement getById(int id) throws IOException {
        return ApiClient.get("/transaksi.php?id=" + id);
    }

    public JsonElement simpan(Map<String, Object> data) throws IOException {
        return ApiClient.post("/transaksi.php", data);
    }

    public String storeTransaksi(String penyajian, String metode, double bayar, List<CartItem> items) throws IOException {
        double subtotal = 0.0;
        List<Map<String, Object>> itemsList = new ArrayList<Map<String, Object>>();

        if (items != null) {
            for (CartItem item : items) {
                double itemSubtotal = item.getSubtotal();
                subtotal += itemSubtotal;

                Map<String, Object> obj = new LinkedHashMap<>();
                obj.put("hidangan_id", item.hidanganId);
                obj.put("nama", item.nama);
                obj.put("harga", item.harga);
                obj.put("qty", item.qty);
                obj.put("promo", item.promo);
                obj.put("subtotal", itemSubtotal);
                itemsList.add(obj);
            }
        }

        double layanan = "Dine In".equalsIgnoreCase(penyajian) ? subtotal * 0.05 : 0.0;
        double pajak = (subtotal + layanan) * 0.10;
        double total = subtotal + layanan + pajak;
        String kodeTransaksi = "TRX-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("kode_transaksi", kodeTransaksi);
        payload.put("penyajian", penyajian);
        payload.put("metode_pembayaran", metode);
        payload.put("subtotal", subtotal);
        payload.put("layanan", layanan);
        payload.put("pajak", pajak);
        payload.put("total", total);
        payload.put("bayar", bayar);
        payload.put("items", itemsList);

        JsonElement res = simpan(payload);
        return extractNoTransaksi(res, kodeTransaksi);
    }

    private String extractNoTransaksi(JsonElement res, String fallback) {
        if (res == null || res.isJsonNull() || !res.isJsonObject()) {
            return fallback;
        }
        JsonObject root = res.getAsJsonObject();
        if (root.has("data") && root.get("data").isJsonObject()) {
            JsonObject data = root.getAsJsonObject("data");
            for (String key : new String[]{"no_transaksi", "kode_transaksi", "kode"}) {
                if (data.has(key) && !data.get(key).isJsonNull()) {
                    return data.get(key).getAsString();
                }
            }
        }
        for (String key : new String[]{"no_transaksi", "kode_transaksi", "kode"}) {
            if (root.has(key) && !root.get(key).isJsonNull()) {
                return root.get(key).getAsString();
            }
        }
        return fallback;
    }
}
