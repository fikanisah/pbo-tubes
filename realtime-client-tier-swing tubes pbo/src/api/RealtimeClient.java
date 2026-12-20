package api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.concurrent.CompletionStage;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RealtimeClient {

    @FunctionalInterface
    public interface EventListener {
        void onEvent(String event, String rawMessage);
    }

    private static final String DEFAULT_WS_URL = "ws://127.0.0.1:3001";

    private final String wsUrl;
    private final EventListener listener;
    private final StringBuilder messageBuffer = new StringBuilder();
    private volatile WebSocket webSocket;
    private volatile boolean running = false;

    public RealtimeClient(EventListener listener) {
        this(DEFAULT_WS_URL, listener);
    }

    public RealtimeClient(String wsUrl, EventListener listener) {
        this.wsUrl = wsUrl;
        this.listener = listener;
    }

    public void connect() {
        running = true;
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        client.newWebSocketBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .buildAsync(URI.create(wsUrl), new WebSocket.Listener() {
                    @Override
                    public void onOpen(WebSocket ws) {
                        webSocket = ws;
                        System.out.println("[WS] Terhubung ke " + wsUrl);
                        ws.request(1);
                    }

                    @Override
                    public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
                        messageBuffer.append(data);
                        if (last) {
                            String raw = messageBuffer.toString();
                            messageBuffer.setLength(0);
                            handleIncomingMessage(raw);
                        }
                        ws.request(1);
                        return null;
                    }

                    @Override
                    public CompletionStage<?> onClose(WebSocket ws, int statusCode, String reason) {
                        System.out.println("[WS] Koneksi ditutup (" + statusCode + "): " + reason);
                        webSocket = null;
                        return null;
                    }

                    @Override
                    public void onError(WebSocket ws, Throwable error) {
                        System.err.println("[WS] Error: " + error.getMessage());
                    }
                })
                .exceptionally(ex -> {
                    if (running) {
                        System.err.println("[WS] Gagal konek ke " + wsUrl + ": " + ex.getMessage());
                    }
                    return null;
                });
    }

    public void disconnect() {
        running = false;
        WebSocket ws = this.webSocket;
        if (ws != null) {
            try {
                ws.sendClose(WebSocket.NORMAL_CLOSURE, "Frame closed").join();
            } catch (Exception ignored) {
            }
            this.webSocket = null;
        }
    }

    private void handleIncomingMessage(String raw) {
        String event = extractJsonString(raw, "event");
        if (!event.isEmpty() && listener != null) {
            listener.onEvent(event, raw);
        }
    }

    private String extractJsonString(String json, String key) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        return m.find() ? m.group(1) : "";
    }
}