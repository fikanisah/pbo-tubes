
package api;

import com.google.gson.JsonElement;
import java.io.IOException;
import java.util.Map;

public class KategoriApi {

    public JsonElement getAll() throws IOException {
        return ApiClient.get("/kategori");
    }

    public JsonElement getById(int id) throws IOException {
        return ApiClient.get("/kategori/" + id);
    }

    public JsonElement tambah(Map<String, Object> data)
            throws IOException {
        return ApiClient.post("/kategori", data);
    }

    public JsonElement ubah(
            int id, Map<String, Object> data)
            throws IOException {
        return ApiClient.put("/kategori/" + id, data);
    }

    public JsonElement hapus(int id) throws IOException {
        return ApiClient.delete("/kategori/" + id);
    }
}
