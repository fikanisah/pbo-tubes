<?php

require_once __DIR__ . '/../config/Config.php';

class WebSocketNotifier
{
    public static function notify(string $event, array $payload = [], string $source = 'php-application-tier'): void
    {
        $url = Config::$WS_BROADCAST_URL ?? 'http://127.0.0.1:3001/broadcast';
        $timeout = max(0.5, (float) (Config::$WS_TIMEOUT ?? 3.0));

        $body = json_encode([
            'event'     => $event,
            'data'      => $payload,
            'source'    => $source,
            'timestamp' => date(DATE_ATOM),
        ], JSON_UNESCAPED_UNICODE);

        if ($body === false) {
            return;
        }

        try {
            if (function_exists('curl_init')) {
                $ch = curl_init($url);
                if ($ch === false) {
                    return;
                }
                curl_setopt_array($ch, [
                    CURLOPT_POST              => true,
                    CURLOPT_POSTFIELDS        => $body,
                    CURLOPT_RETURNTRANSFER    => true,
                    CURLOPT_TIMEOUT_MS        => (int) ($timeout * 1000),
                    CURLOPT_CONNECTTIMEOUT_MS => (int) ($timeout * 1000),
                    CURLOPT_HTTPHEADER        => [
                        'Content-Type: application/json',
                        'Content-Length: ' . strlen($body),
                    ],
                ]);
                @curl_exec($ch);
                @curl_close($ch);
                return;
            }

            $context = stream_context_create([
                'http' => [
                    'method'  => 'POST',
                    'header'  => "Content-Type: application/json\r\n",
                    'content' => $body,
                    'timeout' => $timeout,
                ],
            ]);
            @file_get_contents($url, false, $context);
        } catch (Throwable $e) {
            error_log('WebSocketNotifier error: ' . $e->getMessage());
        }
    }
}