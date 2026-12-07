
package api;

import com.google.gson.JsonElement;
import java.io.IOException;

public class ReportApi {

    public JsonElement getRiwayat() throws IOException {
        return ApiClient.get("/laporan");
    }

    public JsonElement getDetail(int id) throws IOException {
        return ApiClient.get("/laporan/" + id);
    }
}
