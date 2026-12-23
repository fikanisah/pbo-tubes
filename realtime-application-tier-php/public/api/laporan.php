<?php

ini_set('display_errors', 1);
ini_set('display_startup_errors', 1);
error_reporting(E_ALL);

header('Content-Type: application/json; charset=utf-8');

try {

    require_once __DIR__ . '/../../app/service/LaporanService.php';

    $service = new LaporanService();

    $id = filter_input(INPUT_GET, 'id', FILTER_VALIDATE_INT);
    $keyword = trim((string) ($_GET['q'] ?? ''));
    $tanggal = trim((string) ($_GET['tanggal'] ?? ''));

    if ($id !== null && $id !== false && $id > 0) {
        $data = $service->tampilkanDetail($id);
    } else {
        $data = $service->tampilkanLaporan($keyword, $tanggal);
    }

    echo json_encode(
        [
            'success' => true,
            'data' => $data
        ],
        JSON_UNESCAPED_UNICODE | JSON_INVALID_UTF8_SUBSTITUTE
    );

} catch (Throwable $e) {

    http_response_code(500);

    echo json_encode([
        'success' => false,
        'message' => $e->getMessage(),
        'file' => $e->getFile(),
        'line' => $e->getLine()
    ], JSON_PRETTY_PRINT);

}