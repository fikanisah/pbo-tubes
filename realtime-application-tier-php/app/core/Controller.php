<?php
require_once __DIR__ . '/../config/Config.php';

class Controller {
    protected function json(array $data, int $statusCode = 200): void {
        http_response_code($statusCode);
        header('Content-Type: application/json; charset=utf-8');
        header('Access-Control-Allow-Origin: *');
        header('Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS');
        header('Access-Control-Allow-Headers: Content-Type, Authorization');
        echo json_encode($data, JSON_UNESCAPED_UNICODE);
        exit;
    }

    protected function getJsonInput(): array {
        $raw = file_get_contents('php://input');
        if (!$raw) {
            return $_POST ?? [];
        }
        $decoded = json_decode($raw, true);
        return is_array($decoded) ? $decoded : [];
    }

    protected function emitRealtimeEvent(string $event, $data = []): array {
        $payload = [
            'event'     => $event,
            'data'      => $data,
            'source'    => 'php-application-tier',
            'timestamp' => date('c'),
        ];

        $ch = curl_init(Config::$WS_BROADCAST_URL);
        curl_setopt_array($ch, [
            CURLOPT_POST           => true,
            CURLOPT_RETURNTRANSFER => true,
            CURLOPT_HTTPHEADER     => ['Content-Type: application/json'],
            CURLOPT_POSTFIELDS     => json_encode($payload, JSON_UNESCAPED_UNICODE),
            CURLOPT_TIMEOUT        => Config::$WS_TIMEOUT,
        ]);

        $response = curl_exec($ch);
        $httpCode = (int) curl_getinfo($ch, CURLINFO_HTTP_CODE);
        $error    = curl_error($ch);
        curl_close($ch);

        if ($error || $httpCode >= 400) {
            return [
                'sent'    => false,
                'error'   => $error ?: "HTTP status $httpCode",
                'payload' => $payload,
            ];
        }

        return [
            'sent'     => true,
            'httpCode' => $httpCode,
            'response' => json_decode($response, true) ?? $response,
            'payload'  => $payload,
        ];
    }
}