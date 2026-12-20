
package api;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class ApiClient {

    private static final String BASE_URL =
<<<<<<< HEAD
    "http://localhost/realtime-application-tier-php/public/";
=======
        "http://localhost/pbo-tubes/realtime-application-tier-php/public/api";
>>>>>>> 1deac29300e5ff6deee26465a7a888dc277dc692

    private static final Gson GSON = new Gson();

    public static JsonElement get(String endpoint) throws IOException {
        return request("GET", endpoint, null);
    }

    public static JsonElement post(String endpoint, String jsonBody) throws IOException {
        return request("POST", endpoint, jsonBody);
    }

    public static JsonElement post(String endpoint, Map<String, ?> data) throws IOException {
        return request("POST", endpoint,
                data != null ? GSON.toJson(data) : null);
    }

    public static JsonElement put(String endpoint, String jsonBody) throws IOException {
        return request("PUT", endpoint, jsonBody);
    }

    public static JsonElement put(String endpoint, Map<String, ?> data) throws IOException {
        return request("PUT", endpoint,
                data != null ? GSON.toJson(data) : null);
    }

    public static JsonElement delete(String endpoint) throws IOException {
        return request("DELETE", endpoint, null);
    }

    private static JsonElement request(
            String method,
            String endpoint,
            String jsonBody
    ) throws IOException {

        String cleanEndpoint = endpoint.startsWith("/")
                ? endpoint.substring(1)
                : endpoint;

        URL url = URI.create(
                BASE_URL + "/" + cleanEndpoint
        ).toURL();

        HttpURLConnection conn =
                (HttpURLConnection) url.openConnection();

        conn.setRequestMethod(method);
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(10000);

        conn.setRequestProperty(
                "Accept",
                "application/json"
        );

        if (jsonBody != null &&
                ("POST".equals(method) || "PUT".equals(method))) {

            conn.setDoOutput(true);

            conn.setRequestProperty(
                    "Content-Type",
                    "application/json; charset=UTF-8"
            );

            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            }
        }

        int status = conn.getResponseCode();

        InputStream stream = (status >= 200 && status < 300)
                ? conn.getInputStream()
                : conn.getErrorStream();

        StringBuilder response = new StringBuilder();

        if (stream != null) {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            stream,
                            StandardCharsets.UTF_8
                    ))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
            }
        }

        conn.disconnect();

        String body = response.toString().trim();

        if (status < 200 || status >= 300) {
            throw new IOException(
                    "HTTP " + status + " (" + url + "): " + body
            );
        }

        if (body.isEmpty()) {
            return null;
        }

        return JsonParser.parseString(body);
    }
}
