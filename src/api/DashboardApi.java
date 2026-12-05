
package api;

import com.google.gson.JsonElement;
import java.io.IOException;

public class DashboardApi {

    public JsonElement getRingkasan() throws IOException {
        return ApiClient.get("/dashboard");
    }
}
