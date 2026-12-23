package controller;

import api.ApiClient;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import model.Kategori;
import view.panels.Pengaturan;

import javax.swing.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PengaturanController {

    private static final String ENDPOINT = "/kategori.php";
    private final Pengaturan view;

    public PengaturanController(Pengaturan view) {
        this.view = view;
    }

    public void loadCategories() {
        new SwingWorker<List<Kategori>, Void>() {
            @Override
            protected List<Kategori> doInBackground() throws Exception {
                JsonElement res = ApiClient.get(ENDPOINT);
                List<Kategori> list = new ArrayList<>();
                if (res != null && res.isJsonObject()) {
                    JsonObject obj = res.getAsJsonObject();
                    assertSuccess(obj, "Gagal memuat kategori");
                    if (obj.has("data") && obj.get("data").isJsonArray()) {
                        JsonArray arr = obj.getAsJsonArray("data");
                        for (JsonElement el : arr) {
                            if (!el.isJsonObject()) continue;
                            JsonObject row = el.getAsJsonObject();
                            Kategori k = new Kategori();
                            k.setId(row.has("id") ? row.get("id").getAsInt() : 0);
                            k.setNama(str(row, "nama", ""));
                            k.setJumlahMenu(row.has("jumlah_menu") && !row.get("jumlah_menu").isJsonNull()
                                ? row.get("jumlah_menu").getAsInt() : 0);
                            list.add(k);
                        }
                    }
                }
                return list;
            }

            @Override
            protected void done() {
                try {
                    view.renderCategories(get());
                } catch (Exception e) {
                    view.showError("Gagal memuat kategori: " + rootMessage(e));
                }
            }
        }.execute();
    }

    public void reloadFromRealtime() {
        SwingUtilities.invokeLater(this::loadCategories);
    }

    public void createCategory(String nama) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                Map<String, Object> payload = new HashMap<>();
                payload.put("nama", nama);
                JsonElement res = ApiClient.post(ENDPOINT, payload);
                checkResponse(res, "Gagal menambah kategori");
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    view.resetForm();
                    view.showInfo("Kategori berhasil ditambahkan.");
                    loadCategories();
                } catch (Exception e) {
                    view.showError("Gagal menambah kategori: " + rootMessage(e));
                }
            }
        }.execute();
    }

    public void updateCategory(int id, String nama) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                Map<String, Object> payload = new HashMap<>();
                payload.put("nama", nama);
                JsonElement res = ApiClient.put(ENDPOINT + "?id=" + id, payload);
                checkResponse(res, "Gagal memperbarui kategori");
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    view.resetForm();
                    view.showInfo("Kategori berhasil diperbarui.");
                    loadCategories();
                } catch (Exception e) {
                    view.showError("Gagal memperbarui kategori: " + rootMessage(e));
                }
            }
        }.execute();
    }

    public void deleteCategory(int id) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                JsonElement res = ApiClient.delete(ENDPOINT + "?id=" + id);
                checkResponse(res, "Gagal menghapus kategori");
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    view.showInfo("Kategori berhasil dihapus.");
                    loadCategories();
                } catch (Exception e) {
                    view.showError("Gagal menghapus kategori: " + rootMessage(e));
                }
            }
        }.execute();
    }

    private void checkResponse(JsonElement res, String fallback) {
        if (res != null && res.isJsonObject()) {
            assertSuccess(res.getAsJsonObject(), fallback);
        }
    }

    private void assertSuccess(JsonObject obj, String fallback) {
        if (obj.has("status") && "error".equalsIgnoreCase(str(obj, "status", ""))) {
            throw new RuntimeException(str(obj, "message", fallback));
        }
    }

    private String rootMessage(Throwable e) {
        Throwable cur = e;
        while (cur.getCause() != null) {
            cur = cur.getCause();
        }
        return cur.getMessage() != null ? cur.getMessage() : cur.toString();
    }

    private String str(JsonObject o, String k, String def) {
        return (o.has(k) && !o.get(k).isJsonNull()) ? o.get(k).getAsString() : def;
    }
}