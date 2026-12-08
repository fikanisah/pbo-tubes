<?php
require_once __DIR__ . '/../app/core/Controller.php';

class RealtimeEndpoint extends Controller {
    public function handle(): void {
        if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
            header('Access-Control-Allow-Origin: *');
            header('Access-Control-Allow-Methods: GET, POST, OPTIONS');
            header('Access-Control-Allow-Headers: Content-Type');
            http_response_code(204);
            exit;
        }

        $input = $this->getJsonInput();
        $event = trim((string) ($input['event'] ?? $_GET['event'] ?? ''));

        if ($event === '') {
            $this->json([
                'status'  => 'error',
                'message' => 'Parameter "event" wajib diisi (misal: hidangan:updated, transaksi:created).',
            ], 400);
        }

        $data = $input['data'] ?? $input['payload'] ?? [];
        $result = $this->emitRealtimeEvent($event, $data);

        $this->json([
            'status'   => $result['sent'] ? 'ok' : 'error',
            'realtime' => $result,
        ], $result['sent'] ? 200 : 502);
    }
}

(new RealtimeEndpoint())->handle();