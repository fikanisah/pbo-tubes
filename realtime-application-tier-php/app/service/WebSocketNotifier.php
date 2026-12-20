<?php
class WebSocketNotifier {
    public static function notify(string $event, array $payload = []): void {
        // No-op fallback saat notifier belum diaktifkan
    }
}