<?php

header("Content-Type: application/json; charset=utf-8");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type, Authorization");

if ($_SERVER["REQUEST_METHOD"] === "OPTIONS") {
    http_response_code(200);
    exit;
}

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    http_response_code(405);
    echo json_encode([
        "status" => "error",
        "message" => "Gunakan metode POST"
    ], JSON_UNESCAPED_UNICODE);
    exit;
}

require_once dirname(__DIR__) . '/app/controllers/LoginController.php';

$raw = file_get_contents("php://input");
$data = json_decode($raw ?: "{}", true);

if (!is_array($data)) {
    $data = $_POST;
}

try {
    $controller = new LoginController();
    $result = $controller->login($data ?? []);

    $status = $result["status"] ?? "error";
    if ($status !== "success") {
        http_response_code(401);
    }

    echo json_encode($result, JSON_UNESCAPED_UNICODE);
} catch (Throwable $e) {
    error_log("Login API error: " . $e->getMessage() . " in " . $e->getFile() . ":" . $e->getLine());
    http_response_code(500);
    echo json_encode([
        "status" => "error",
        "message" => "Terjadi kesalahan server"
    ], JSON_UNESCAPED_UNICODE);
}