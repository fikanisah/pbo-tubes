<?php
// public/api/transaksi_store.php
header('Content-Type: application/json; charset=utf-8');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: POST, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type, Authorization');

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(204);
    exit;
}

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode(['status' => 'error', 'message' => 'Gunakan metode POST'], JSON_UNESCAPED_UNICODE);
    exit;
}

require_once dirname(__DIR__) . '/app/config/Database.php'; // menyediakan $pdo (PDO)
require_once dirname(__DIR__) . '/app/dao/PosDAO.php';
require_once dirname(__DIR__) . '/app/service/PosService.php';
require_once dirname(__DIR__) . '/app/controllers/PosController.php';

// Sesuaikan path file WebSocketNotifier jika lokasinya berbeda (mis. app/services/ atau app/utils/)
$notifierPath = dirname(__DIR__) . '/app/service/WebSocketNotifier.php';
if (file_exists($notifierPath)) {
    require_once $notifierPath;
}

$raw = file_get_contents('php://input');
$body = json_decode($raw ?: '', true);

if (!is_array($body)) {
    http_response_code(400);
    echo json_encode(['status' => 'error', 'message' => 'Payload JSON tidak valid'], JSON_UNESCAPED_UNICODE);
    exit;
}

try {
    $notifier = class_exists('WebSocketNotifier')
        ? new WebSocketNotifier('http://localhost:3000/notify')
        : null;

    $pdo = Database::getConnection();
    $dao = new PosDAO($pdo);
    $service = new PosService($dao, $notifier);
    $controller = new PosController($service);

    $controller->storeTransaksi($body);
} catch (Throwable $e) {
    error_log('transaksi_store error: ' . $e->getMessage());
    http_response_code(500);
    echo json_encode(['status' => 'error', 'message' => 'Gagal menyimpan transaksi'], JSON_UNESCAPED_UNICODE);
}