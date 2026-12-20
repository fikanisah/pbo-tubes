<?php

header("Content-Type: application/json");

require_once __DIR__ . "/../../app/controllers/LoginController.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    http_response_code(405);
    echo json_encode([
        "status" => "error",
        "message" => "Gunakan metode POST"
    ]);
    exit;
}

$data = json_decode(file_get_contents("php://input"), true);

try {
    $controller = new LoginController();
    $result = $controller->login($data ?? []);

    if ($result["status"] !== "success") {
        http_response_code(401);
    }

    echo json_encode($result);

} catch (Throwable $e) {
    http_response_code(500);
    echo json_encode([
        "status" => "error",
        "message" => "Terjadi kesalahan server"
    ]);
}
