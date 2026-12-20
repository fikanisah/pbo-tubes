package api;

import com.google.gson.JsonElement;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class LoginApi {

    public JsonElement login(
            String username,
            String password
    ) throws IOException {

        Map<String, Object> data = new HashMap<>();

        data.put("username", username);
        data.put("password", password);

        return ApiClient.post("api/login.php", data);
    }
}
