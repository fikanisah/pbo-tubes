package ws;

import javax.swing.SwingUtilities;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public final class RealtimeStatusBus {
    private static volatile boolean connected = false;
    private static final List<Consumer<Boolean>> LISTENERS = new CopyOnWriteArrayList<>();

    private RealtimeStatusBus() {}

    public static void setConnected(boolean value) {
        connected = value;
        for (Consumer<Boolean> listener : LISTENERS) {
            SwingUtilities.invokeLater(() -> listener.accept(value));
        }
    }

    public static boolean isConnected() {
        return connected;
    }

    public static void register(Consumer<Boolean> listener) {
        if (listener == null) return;
        LISTENERS.add(listener);
        boolean current = connected;
        SwingUtilities.invokeLater(() -> listener.accept(current));
    }
}