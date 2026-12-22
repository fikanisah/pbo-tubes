<?php

require_once __DIR__ . '/../service/TransaksiService.php';

class TransaksiController {
    private TransaksiService $service;

    public function __construct(?TransaksiService $service = null) {
        $this->service = $service ?? new TransaksiService();
    }

    public function index(): void {
        try {
            $this->jsonResponse(200, [
                'status' => 'ok',
                'data'   => $this->service->daftarTransaksi(),
            ]);
        } catch (Throwable $e) {
            $this->jsonResponse(500, [
                'status'  => 'error',
                'message' => $this->isDebugMode() ? $e->getMessage() : 'Gagal memuat transaksi',
            ]);
        }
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
                'message' => $this->isDebugMode() ? $e->getMessage() : 'Gagal menyimpan transaksi',
            ]);
        }
    }

    private function isDebugMode(): bool {
        if (class_exists('Config')) {
            if (defined('Config::DEBUG_MODE')) {
                return (bool) Config::DEBUG_MODE;
            }
            if (property_exists('Config', 'DEBUG_MODE')) {
                $ref = new ReflectionProperty('Config', 'DEBUG_MODE');
                if ($ref->isStatic()) {
                    return (bool) $ref->getValue();
                }
            }
        }

        $env = getenv('APP_DEBUG');
        if ($env !== false) {
            return in_array(strtolower((string) $env), ['1', 'true', 'yes', 'on'], true);
        }

        return true;
    }

    private function jsonResponse(int $code, array $payload): void {
        if (ob_get_level() > 0) {
            ob_clean();
        }
        http_response_code($code);
        header('Content-Type: application/json; charset=utf-8');
        echo json_encode($payload, JSON_UNESCAPED_UNICODE);
    }
}