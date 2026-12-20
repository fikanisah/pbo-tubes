<?php

header('Content-Type: application/json; charset=utf-8');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type, Authorization');

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit;
}

require_once __DIR__ . '/../../app/service/HidanganService.php';

$service = new HidanganService();
$method = $_SERVER['REQUEST_METHOD'] ?? 'GET';
$id = isset($_GET['id']) ? (int) $_GET['id'] : 0;

try {
    if ($method === 'GET') {
        $data = $service->listMenus();
        echo json_encode(['status' => 'success', 'data' => $data], JSON_UNESCAPED_UNICODE);
        exit;
    }

    $body = json_decode(file_get_contents('php://input'), true);
    if (!is_array($body)) {
        $body = [];
    }

    if ($method === 'POST') {
        $created = $service->createMenu($body);
        http_response_code(201);
        echo json_encode(['status' => 'success', 'data' => $created], JSON_UNESCAPED_UNICODE);
        exit;
    }

    if ($method === 'PUT') {
        $updated = $service->updateMenu($id, $body);
        if (!$updated) {
            http_response_code(404);
            echo json_encode(['status' => 'error', 'message' => 'Menu tidak ditemukan.'], JSON_UNESCAPED_UNICODE);
            exit;
        }
        echo json_encode(['status' => 'success', 'data' => $updated], JSON_UNESCAPED_UNICODE);
        exit;
    }

    if ($method === 'DELETE') {
        $deleted = $service->deleteMenu($id);
        if (!$deleted) {
            http_response_code(404);
            echo json_encode(['status' => 'error', 'message' => 'Menu tidak ditemukan.'], JSON_UNESCAPED_UNICODE);
            exit;
        }
        echo json_encode(['status' => 'success', 'message' => 'Menu dihapus.'], JSON_UNESCAPED_UNICODE);
        exit;
    }

    http_response_code(405);
    echo json_encode(['status' => 'error', 'message' => 'Metode tidak diizinkan.'], JSON_UNESCAPED_UNICODE);
} catch (InvalidArgumentException $e) {
    http_response_code(422);
    echo json_encode(['status' => 'error', 'message' => $e->getMessage()], JSON_UNESCAPED_UNICODE);
} catch (Throwable $e) {
    http_response_code(500);
    echo json_encode(['status' => 'error', 'message' => 'Kesalahan server: ' . $e->getMessage()], JSON_UNESCAPED_UNICODE);
}