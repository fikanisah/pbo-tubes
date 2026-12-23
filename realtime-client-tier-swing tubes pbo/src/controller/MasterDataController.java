package controller;

import api.ApiClient;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import model.MenuProduk;
import view.panels.MasterData;

import javax.swing.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MasterDataController {

    private static final String ENDPOINT = "/hidangan.php";
    private static final String KATEGORI_ENDPOINT = "/kategori.php";
    private final MasterData view;

    public MasterDataController(MasterData view) {
        this.view = view;
    }

    public void loadMenus() {
        new SwingWorker<List<MenuProduk>, Void>() {
            @Override
            protected List<MenuProduk> doInBackground() throws Exception {
                JsonElement res = ApiClient.get(ENDPOINT);
                List<MenuProduk> list = new ArrayList<>();
                if (res != null && res.isJsonObject()) {
                    JsonObject obj = res.getAsJsonObject();
                    assertSuccess(obj, "Gagal memuat daftar menu");
                    if (obj.has("data") && obj.get("data").isJsonArray()) {
                        JsonArray arr = obj.getAsJsonArray("data");
                        for (JsonElement el : arr) {
                            if (!el.isJsonObject()) continue;
                            JsonObject row = el.getAsJsonObject();
                            MenuProduk m = new MenuProduk();
                            m.setId(row.has("id") ? row.get("id").getAsInt() : 0);
                            m.setNama(str(row, "nama", ""));
                            m.setKategori(str(row, "kategori", "Coffee"));
                            m.setHargaDasar(dbl(row, "harga_dasar", 0));
                            if (row.has("harga_promo") && !row.get("harga_promo").isJsonNull()) {
                                double p = row.get("harga_promo").getAsDouble();
                                m.setHargaPromo(p > 0 ? p : null);
                            }
                            m.setStatus(str(row, "status", "Aktif"));
                            list.add(m);
                        }
                    }
                }
                return list;
            }

            @Override
            protected void done() {
                try {
                    view.renderMenus(get());
                } catch (Exception e) {
                    view.showError("Gagal memuat daftar menu: " + rootMessage(e));
                }
            }
        }.execute();
    }

    public void reloadFromRealtime() {
        SwingUtilities.invokeLater(this::loadMenus);
    }

    public void syncCategoriesFromApi() {
        new SwingWorker<List<String>, Void>() {
            @Override
            protected List<String> doInBackground() throws Exception {
                JsonElement res = ApiClient.get(KATEGORI_ENDPOINT);
                List<String> names = new ArrayList<>();
                if (res != null && res.isJsonObject()) {
                    JsonObject obj = res.getAsJsonObject();
                    assertSuccess(obj, "Gagal memuat kategori");
                    if (obj.has("data") && obj.get("data").isJsonArray()) {
                        JsonArray arr = obj.getAsJsonArray("data");
                        for (JsonElement el : arr) {
                            if (!el.isJsonObject()) continue;
                            JsonObject row = el.getAsJsonObject();
                            String nama = str(row, "nama", "");
                            if (!nama.isBlank()) {
                                names.add(nama);
                            }
                        }
                    }
                }
                return names;
            }

            @Override
            protected void done() {
                try {
                    view.setCategoryOptions(get());
                } catch (Exception ignored) {
                }
            }
        }.execute();
    }

    public void createMenu(MenuProduk menu) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                JsonElement res = ApiClient.post(ENDPOINT, toPayload(menu));
                checkResponse(res, "Gagal menambah menu");
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    view.resetForm();
                    view.showInfo("Menu berhasil disimpan.");
                    loadMenus();
                } catch (Exception e) {
                    view.showError("Gagal menambah menu: " + rootMessage(e));
                }
            }
        }.execute();
    }

    public void updateMenu(MenuProduk menu) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                JsonElement res = ApiClient.put(ENDPOINT + "?id=" + menu.getId(), toPayload(menu));
                checkResponse(res, "Gagal memperbarui menu");
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    view.resetForm();
                    view.showInfo("Menu berhasil diperbarui.");
                    loadMenus();
                } catch (Exception e) {
                    view.showError("Gagal memperbarui menu: " + rootMessage(e));
                }
            }
        }.execute();
    }

    public void deleteMenu(int id) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                JsonElement res = ApiClient.delete(ENDPOINT + "?id=" + id);
                checkResponse(res, "Gagal menghapus menu");
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    view.showInfo("Menu berhasil dihapus.");
                    loadMenus();
                } catch (Exception e) {
                    view.showError("Gagal menghapus menu: " + rootMessage(e));
                }
            }
        }.execute();
    }

    private void checkResponse(JsonElement res, String fallbackMsg) {
        if (res != null && res.isJsonObject()) {
            assertSuccess(res.getAsJsonObject(), fallbackMsg);
        }
    }

    private void assertSuccess(JsonObject obj, String fallbackMsg) {
        if (obj.has("status") && "error".equalsIgnoreCase(str(obj, "status", ""))) {
            String msg = str(obj, "message", fallbackMsg);
            throw new RuntimeException(msg);
        }
    }

    private String rootMessage(Throwable e) {
        Throwable cur = e;
        while (cur.getCause() != null) {
            cur = cur.getCause();
        }
        return cur.getMessage() != null ? cur.getMessage() : cur.toString();
    }

    private Map<String, Object> toPayload(MenuProduk m) {
        Map<String, Object> map = new HashMap<>();
        map.put("nama", m.getNama());
        map.put("kategori", m.getKategori());
        map.put("harga_dasar", m.getHargaDasar());
        map.put("harga_promo", m.getHargaPromo());
        map.put("status", m.getStatus());
        return map;
    }

    private String str(JsonObject o, String k, String def) {
        return (o.has(k) && !o.get(k).isJsonNull()) ? o.get(k).getAsString() : def;
    }

    private double dbl(JsonObject o, String k, double def) {
        return (o.has(k) && !o.get(k).isJsonNull()) ? o.get(k).getAsDouble() : def;
    }
}