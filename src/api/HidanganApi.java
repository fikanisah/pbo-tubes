
package api;

import com.google.gson.JsonElement;
import java.io.IOException;
import java.util.Map;

public class HidanganApi {

    public JsonElement getAll() throws IOException {
        return ApiClient.get("/hidangan");
    }

    public JsonElement getById(int id) throws IOException {
        return ApiClient.get("/hidangan/" + id);
    }

    public JsonElement tambah(Map<String, Object> data)
            throws IOException {
        return ApiClient.post("/hidangan", data);
    }

    public JsonElement ubah(
            int id, Map<String, Object> data)
            throws IOException {
        return ApiClient.put("/hidangan/" + id, data);
    }

    public JsonElement hapus(int id) throws IOException {
        return ApiClient.delete("/hidangan/" + id);
    }
}
