package ws;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public class PosWebSocketClient {
    private final URI uri;
    private final Consumer<String> onMessage;
    private final Consumer<Boolean> onConnectionChanged;
    private final AtomicBoolean closed = new AtomicBoolean(false);
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "pos-ws-reconnect");
        t.setDaemon(true);
        return t;
    });

    private volatile WebSocket socket;

    public PosWebSocketClient(String wsUrl, Consumer<String> onMessage, Consumer<Boolean> onConnectionChanged) {
        this.uri = URI.create(wsUrl);
        this.onMessage = onMessage != null ? onMessage : s -> {};
        this.onConnectionChanged = onConnectionChanged != null ? onConnectionChanged : b -> {};
    }

    public void connect() {
        closed.set(false);
        openSocket();
    }

    private void openSocket() {
        if (closed.get()) return;

        try {
            HttpClient.newHttpClient()
                .newWebSocketBuilder()
                .buildAsync(uri, new WebSocket.Listener() {
                    private final StringBuilder buffer = new StringBuilder();

                    @Override
                    public void onOpen(WebSocket webSocket) {
                        socket = webSocket;
                        onConnectionChanged.accept(true);
                        WebSocket.Listener.super.onOpen(webSocket);
                    }

                    @Override
                    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                        buffer.append(data);
                        if (last) {
                            String msg = buffer.toString();
                            buffer.setLength(0);
                            onMessage.accept(msg);
                        }
                        return WebSocket.Listener.super.onText(webSocket, data, last);
                    }

                    @Override
                    public CompletionStage<?> onBinary(WebSocket webSocket, ByteBuffer data, boolean last) {
                        return WebSocket.Listener.super.onBinary(webSocket, data, last);
                    }

                    @Override
                    public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
                        socket = null;
                        onConnectionChanged.accept(false);
                        scheduleReconnect();
                        return WebSocket.Listener.super.onClose(webSocket, statusCode, reason);
                    }

                    @Override
                    public void onError(WebSocket webSocket, Throwable error) {
                        socket = null;
                        onConnectionChanged.accept(false);
                        scheduleReconnect();
                    }
                });
        } catch (Exception ex) {
            onConnectionChanged.accept(false);
            scheduleReconnect();
        }
    }

    private void scheduleReconnect() {
        if (closed.get() || scheduler.isShutdown()) return;
        scheduler.schedule(this::openSocket, 3, TimeUnit.SECONDS);
    }

    public void close() {
        closed.set(true);
        WebSocket current = socket;
        socket = null;
        if (current != null) {
            try {
                current.sendClose(WebSocket.NORMAL_CLOSURE, "closing");
            } catch (Exception ignored) {
            }
        }
        scheduler.shutdownNow();
    }
}