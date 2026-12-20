package api;

import com.google.gson.JsonElement;
import java.io.IOException;

public class DashboardApi {

    public JsonElement getSummary() throws IOException {
        return ApiClient.get("/dashboard.php");
    }
}
