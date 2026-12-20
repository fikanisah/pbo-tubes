<?php

$configCandidates = [
    __DIR__ . '/../config/Config.php',
    __DIR__ . '/../../config/Config.php',
];

foreach ($configCandidates as $configPath) {
    if (is_file($configPath)) {
        require_once $configPath;
        break;
    }
}

class Controller {
    protected function json(array $data, int $statusCode = 200): void {
        if (ob_get_level() > 0) {
            ob_clean();
        }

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
        if ($raw === false || trim($raw) === '') {
            return is_array($_POST) ? $_POST : [];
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

        $broadcastUrl = class_exists('Config') && isset(Config::$WS_BROADCAST_URL)
            ? Config::$WS_BROADCAST_URL
            : 'http://127.0.0.1:3001/broadcast';

        $timeout = class_exists('Config') && isset(Config::$WS_TIMEOUT)
            ? (int) Config::$WS_TIMEOUT
            : 3;

        if (!function_exists('curl_init')) {
            return [
                'sent'    => false,
                'error'   => 'Ekstensi cURL PHP tidak aktif',
                'payload' => $payload,
            ];
        }

        $ch = curl_init($broadcastUrl);
        if ($ch === false) {
            return [
                'sent'    => false,
                'error'   => 'Gagal menginisialisasi cURL',
                'payload' => $payload,
            ];
        }

        curl_setopt_array($ch, [
            CURLOPT_POST           => true,
            CURLOPT_RETURNTRANSFER => true,
            CURLOPT_HTTPHEADER     => ['Content-Type: application/json'],
            CURLOPT_POSTFIELDS     => json_encode($payload, JSON_UNESCAPED_UNICODE),
            CURLOPT_TIMEOUT        => $timeout,
        ]);

        $response = curl_exec($ch);
        $httpCode = (int) curl_getinfo($ch, CURLINFO_HTTP_CODE);
        $error    = curl_error($ch);
        curl_close($ch);

        if ($error !== '' || $httpCode >= 400 || $response === false) {
            return [
                'sent'    => false,
                'error'   => $error !== '' ? $error : "HTTP status $httpCode",
                'payload' => $payload,
            ];
        }

        $decodedResponse = json_decode($response, true);

        return [
            'sent'     => true,
            'httpCode' => $httpCode,
            'response' => $decodedResponse ?? $response,
            'payload'  => $payload,
        ];
    }
}