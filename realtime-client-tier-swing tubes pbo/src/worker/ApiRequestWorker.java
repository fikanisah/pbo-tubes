package worker;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.function.Consumer;
import javax.swing.SwingWorker;

public class ApiRequestWorker extends SwingWorker<String, Void> {
    private final String url;
    private final String method;
    private final String jsonBody;
    private final Consumer<String> onSuccess;
    private final Consumer<String> onError;

    public ApiRequestWorker(
            String url,
            String method,
            String jsonBody,
            Consumer<String> onSuccess,
            Consumer<String> onError
    ) {
        this.url = url;
        this.method = method;
        this.jsonBody = jsonBody;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected String doInBackground() throws Exception {
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        HttpRequest.Builder req = HttpRequest.newBuilder().uri(URI.create(url)).timeout(Duration.ofSeconds(5));
        if ("POST".equalsIgnoreCase(method)) {
            req.header("Content-Type", "application/json")
               .POST(HttpRequest.BodyPublishers.ofString(jsonBody == null ? "{}" : jsonBody));
        } else {
            req.GET();
        }
        HttpResponse<String> res = client.send(req.build(), HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() < 200 || res.statusCode() >= 300) {
            throw new RuntimeException("HTTP " + res.statusCode() + ": " + res.body());
        }
        return res.body();
    }

    @Override
    protected void done() {
        try {
            if (onSuccess != null) onSuccess.accept(get());
        } catch (Exception ex) {
            if (onError != null) onError.accept(ex.getMessage());
        }
    }
}