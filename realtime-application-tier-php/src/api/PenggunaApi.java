
package api;

import com.google.gson.JsonElement;
import java.io.IOException;
import java.util.Map;

public class PenggunaApi {

    public JsonElement getAll() throws IOException {
        return ApiClient.get("/pengguna");
    }

    public JsonElement getById(int id) throws IOException {
        return ApiClient.get("/pengguna/" + id);
    }

    public JsonElement tambah(Map<String, Object> data)
            throws IOException {
        return ApiClient.post("/pengguna", data);
    }

    public JsonElement ubah(
            int id, Map<String, Object> data)
            throws IOException {
        return ApiClient.put("/pengguna/" + id, data);
    }

    public JsonElement hapus(int id) throws IOException {
        return ApiClient.delete("/pengguna/" + id);
    }
}
