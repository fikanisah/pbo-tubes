<?php

require_once __DIR__ . '/../service/PosService.php';

class PosController {
    private PosService $service;

    public function __construct(PosService $service) {
        $this->service = $service;
    }

    public function menus(): void {
        header('Content-Type: application/json; charset=utf-8');
        echo json_encode(['status' => 'success', 'data' => $this->service->getMenus()]);
    }

    public function dashboard(): void {
        header('Content-Type: application/json; charset=utf-8');
        echo json_encode(['status' => 'success', 'data' => $this->service->getDashboardPayload()]);
    }

    public function struk(int $id): void {
        header('Content-Type: application/json; charset=utf-8');
        $data = $this->service->getStruk($id);
        if (!$data) {
            http_response_code(404);
            echo json_encode(['status' => 'error', 'message' => 'Transaksi tidak ditemukan.']);
            return;
        }
        echo json_encode(['status' => 'success', 'data' => $data]);
    }

    public function storeTransaksi(array $body): void {
        header('Content-Type: application/json; charset=utf-8');
        try {
            $saved = $this->service->simpanTransaksi($body);
            http_response_code(201);
            echo json_encode([
                'status'  => 'success',
                'message' => 'Transaksi berhasil disimpan.',
                'data'    => $saved,
            ]);
        } catch (InvalidArgumentException $e) {
            http_response_code(400);
            echo json_encode(['status' => 'error', 'message' => $e->getMessage()]);
        } catch (Throwable $e) {
            http_response_code(500);
            echo json_encode(['status' => 'error', 'message' => 'Gagal menyimpan transaksi.']);
        }
    }
}