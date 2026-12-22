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
        "http://localhost/pbo-tubes/realtime-application-tier-php/public/api";

    private static final Gson GSON = new Gson();

    public static JsonElement get(String endpoint) throws IOException {
        return requestRaw("GET", endpoint, null);
    }

    public static JsonElement post(String endpoint, Map<String, Object> body) throws IOException {
        String jsonBody = (body == null) ? "{}" : GSON.toJson(body);
        return requestRaw("POST", endpoint, jsonBody);
    }

    public static JsonElement post(String endpoint, String rawJsonBody) throws IOException {
        return requestRaw("POST", endpoint, rawJsonBody);
    }

    public static JsonElement put(String endpoint, Map<String, Object> body) throws IOException {
        String jsonBody = (body == null) ? "{}" : GSON.toJson(body);
        return requestRaw("PUT", endpoint, jsonBody);
    }

    public static JsonElement put(String endpoint, String rawJsonBody) throws IOException {
        return requestRaw("PUT", endpoint, rawJsonBody);
    }

    public static JsonElement delete(String endpoint) throws IOException {
        return requestRaw("DELETE", endpoint, null);
    }

    private static String buildUrl(String endpoint) {
        String path = (endpoint == null) ? "" : endpoint.trim();
        if ("/public/Login.php".equalsIgnoreCase(path) || "public/Login.php".equalsIgnoreCase(path)) {
            path = "/login.php";
        }
        if (!path.isEmpty() && !path.startsWith("/")) {
            path = "/" + path;
        }
        String base = BASE_URL.endsWith("/") ? BASE_URL.substring(0, BASE_URL.length() - 1) : BASE_URL;
        return base + path;
    }

    private static JsonElement requestRaw(String method, String endpoint, String rawJsonBody) throws IOException {
        URL url = URI.create(buildUrl(endpoint)).toURL();
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod(method);
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);
        conn.setRequestProperty("Accept", "application/json");

        if (rawJsonBody != null && ("POST".equals(method) || "PUT".equals(method))) {
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            try (OutputStream os = conn.getOutputStream()) {
                os.write(rawJsonBody.getBytes(StandardCharsets.UTF_8));
            }
        }

        int status = conn.getResponseCode();
        InputStream stream = (status >= 200 && status < 300) ? conn.getInputStream() : conn.getErrorStream();
        String responseText = readStream(stream);

        if (status < 200 || status >= 300) {
            throw new IOException("HTTP " + status + " (" + url + "): " + cleanErrorText(responseText));
        }

        if (responseText == null || responseText.isBlank()) {
            return null;
        }

        // Buang UTF-8 BOM jika ada, lalu cek apakah respons benar-benar JSON
        String trimmed = responseText.replace("\uFEFF", "").trim();
        if (!trimmed.startsWith("{") && !trimmed.startsWith("[")) {
            throw new IOException("Respons server bukan JSON (" + url + "): " + cleanErrorText(trimmed));
        }
        return JsonParser.parseString(trimmed);
    }

    private static String cleanErrorText(String raw) {
        if (raw == null) {
            return "";
        }
        String plain = raw.replaceAll("<[^>]+>", " ")
                          .replace("&quot;", "\"")
                          .replace("&#039;", "'")
                          .replace("&amp;", "&")
                          .replaceAll("\\s+", " ")
                          .trim();
        return plain.substring(0, Math.min(plain.length(), 280));
    }

    private static String readStream(InputStream stream) throws IOException {
        if (stream == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }
}