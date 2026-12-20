package api;

import com.google.gson.JsonElement;
import java.io.IOException;
import java.util.Map;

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
}
