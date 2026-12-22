<?php

class WsNotifier
{
    private string $emitUrl;
    private int $timeoutSec;

    public function __construct(
        string $emitUrl = 'http://127.0.0.1:3000/emit',
        int $timeoutSec = 1
    ) {
        $this->emitUrl    = $emitUrl;
        $this->timeoutSec = max(1, $timeoutSec);
    }

    public function tryBroadcast(string $event, array $data): void
    {
        try {
            $payload = json_encode([
                'event'     => $event,
                'data'      => $data,
                'timestamp' => date(DATE_ATOM),
            ], JSON_UNESCAPED_UNICODE);

            if ($payload === false) {
                return;
            }

            if (function_exists('curl_init')) {
                $ch = curl_init($this->emitUrl);
                if ($ch === false) {
                    return;
                }
                curl_setopt_array($ch, [
                    CURLOPT_POST           => true,
                    CURLOPT_POSTFIELDS     => $payload,
                    CURLOPT_RETURNTRANSFER => true,
                    CURLOPT_TIMEOUT        => $this->timeoutSec,
                    CURLOPT_CONNECTTIMEOUT => $this->timeoutSec,
                    CURLOPT_HTTPHEADER     => [
                        'Content-Type: application/json',
                        'Content-Length: ' . strlen($payload),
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
                    'content' => $payload,
                    'timeout' => $this->timeoutSec,
                ],
            ]);
            @file_get_contents($this->emitUrl, false, $context);
        } catch (Throwable $e) {
            error_log('WsNotifier skipped: ' . $e->getMessage());
        }
    }
}