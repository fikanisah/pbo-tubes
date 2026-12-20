<?php

require_once __DIR__ . '/../service/TransaksiService.php';

class TransaksiController {
    private TransaksiService $service;

    public function __construct(?TransaksiService $service = null) {
        $this->service = $service ?? new TransaksiService();
    }

    public function index(): void {
        $this->jsonResponse(200, [
            'status' => 'ok',
            'data'   => $this->service->daftarTransaksi(),
        ]);
    }

    public function store(): void {
        $raw = file_get_contents('php://input');
        $body = json_decode($raw ?: '', true);
        if (!is_array($body)) {
            $body = $_POST;
        }

        try {
            $created = $this->service->buatTransaksi($body);
            $this->jsonResponse(201, [
                'status' => 'ok',
                'data'   => $created,
            ]);
        } catch (Throwable $e) {
            $this->jsonResponse(500, [
                'status'  => 'error',
                'message' => Config::$DEBUG_MODE ? $e->getMessage() : 'Gagal menyimpan transaksi',
            ]);
        }
    }

    private function jsonResponse(int $code, array $payload): void {
        http_response_code($code);
        header('Content-Type: application/json; charset=utf-8');
        echo json_encode($payload, JSON_UNESCAPED_UNICODE);
    }
}