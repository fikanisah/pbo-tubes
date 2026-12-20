<?php

header('Content-Type: application/json; charset=UTF-8');

require_once __DIR__ . '/../../app/controllers/LoginController.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);

    echo json_encode([
        'status' => 'error',
        'message' => 'Gunakan metode POST.'
    ]);

    exit;
}

try {
    $data = json_decode(
        file_get_contents('php://input'),
        true
    );

    if (!is_array($data)) {
        http_response_code(400);

        echo json_encode([
            'status' => 'error',
            'message' => 'Data login tidak valid.'
        ]);

        exit;
    }

    $controller = new LoginController();
    $result = $controller->login($data);

    if ($result['status'] === 'error') {
        http_response_code(401);
    }

    echo json_encode($result);

} catch (Throwable $e) {
    http_response_code(500);

    echo json_encode([
        'status' => 'error',
        'message' => 'Terjadi kesalahan pada server.'
    ]);
}
