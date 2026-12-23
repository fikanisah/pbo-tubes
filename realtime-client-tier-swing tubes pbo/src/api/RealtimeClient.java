package api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import ws.RealtimeStatusBus;

public class RealtimeClient {

    @FunctionalInterface
    public interface EventListener {
        void onEvent(String event, String rawMessage);
    }

    private static final String DEFAULT_WS_URL = "ws://127.0.0.1:3001";
    private static final long RECONNECT_DELAY_SECONDS = 3L;

    private final String wsUrl;
    private final EventListener listener;
    private final StringBuilder messageBuffer = new StringBuilder();
    private final AtomicBoolean reconnectScheduled = new AtomicBoolean(false);
    private final ScheduledExecutorService reconnectScheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "realtime-client-reconnect");
        t.setDaemon(true);
        return t;
    });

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
        reconnectScheduled.set(false);
        openSocket();
    }

    private void openSocket() {
        if (!running) {
            return;
        }

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        client.newWebSocketBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .buildAsync(URI.create(wsUrl), new WebSocket.Listener() {
                    @Override
                    public void onOpen(WebSocket ws) {
                        webSocket = ws;
                        reconnectScheduled.set(false);
                        RealtimeStatusBus.setConnected(true);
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
                        RealtimeStatusBus.setConnected(false);
                        scheduleReconnect();
                        return null;
                    }

                    @Override
                    public void onError(WebSocket ws, Throwable error) {
                        System.err.println("[WS] Error: " + error.getMessage());
                        webSocket = null;
                        RealtimeStatusBus.setConnected(false);
                        scheduleReconnect();
                    }
                })
                .exceptionally(ex -> {
                    webSocket = null;
                    RealtimeStatusBus.setConnected(false);
                    if (running) {
                        System.err.println("[WS] Gagal konek ke " + wsUrl + ": " + ex.getMessage());
                        scheduleReconnect();
                    }
                    return null;
                });
    }

    private void scheduleReconnect() {
        if (!running) {
            return;
        }
        if (reconnectScheduled.compareAndSet(false, true)) {
            reconnectScheduler.schedule(() -> {
                reconnectScheduled.set(false);
                if (running) {
                    openSocket();
                }
            }, RECONNECT_DELAY_SECONDS, TimeUnit.SECONDS);
        }
    }

    public void disconnect() {
        running = false;
        RealtimeStatusBus.setConnected(false);
        reconnectScheduler.shutdownNow();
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