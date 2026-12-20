<?php
$route = $_GET['route'] ?? '';

switch ($route) {
    case 'dashboard':
        require __DIR__ . '/../app/controllers/DashboardController.php';
        exit;
    case 'transaksi':
        require_once __DIR__ . '/../app/controllers/TransaksiController.php';
        $controller = new TransaksiController();
        if (strtoupper($_SERVER['REQUEST_METHOD'] ?? 'GET') === 'POST') {
            $controller->store();
        } else {
            $controller->index();
        }
        exit;
    case 'transaksi_store':
        require __DIR__ . '/transaksi_store.php';
        exit;
}

http_response_code(404);
header('Content-Type: application/json; charset=utf-8');
echo json_encode(['status' => 'error', 'message' => 'Route tidak ditemukan']);