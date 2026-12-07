<?php
error_reporting(E_ALL);
ini_set('display_errors', 1);

header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Origin: *");

$baseDir = __DIR__;
require_once $baseDir . '/app/config/Config.php';
require_once $baseDir . '/app/config/Database.php';
require_once $baseDir . '/app/core/Model.php';
require_once $baseDir . '/app/core/Controller.php';

$coreApp = $baseDir . '/app/core/App.php';
if (file_exists($coreApp)) {
    require_once $coreApp;
}

// Muat semua file model & service yang ada di app/models dan app/services
foreach (glob($baseDir . '/app/models/*.php') ?: [] as $modelFile) {
    require_once $modelFile;
}
foreach (glob($baseDir . '/app/services/*.php') ?: [] as $serviceFile) {
    require_once $serviceFile;
}

// Daftar controller yang sesuai dengan sisi Java Swing
$allowedControllers = [
    'DashboardController',
    'ManajemenUserController',
    'MasterDataController',
    'PengaturanController',
    'ReportController',
    'TransaksiController',
];

$requestedController = $_GET['controller'] ?? 'DashboardController';
if (!in_array($requestedController, $allowedControllers, true)) {
    http_response_code(400);
    echo json_encode([
        'status' => 'error',
        'message' => "Controller '$requestedController' tidak dikenal",
        'available_controllers' => $allowedControllers
    ]);
    exit;
}

$controllerFile = $baseDir . "/app/controllers/{$requestedController}.php";
if (!file_exists($controllerFile)) {
    http_response_code(404);
    echo json_encode([
        'status' => 'error',
        'message' => "File app/controllers/{$requestedController}.php belum dibuat"
    ]);
    exit;
}

require_once $controllerFile;

try {
    if (!class_exists($requestedController)) {
        throw new RuntimeException("Class '$requestedController' tidak ditemukan di {$requestedController}.php");
    }

    $controller = new $requestedController();
    $action = $_GET['action'] ?? 'index';

    if (!method_exists($controller, $action)) {
        http_response_code(404);
        echo json_encode([
            'status' => 'error',
            'message' => "Method '$action' tidak ditemukan di $requestedController",
            'available_methods' => get_class_methods($controller)
        ]);
        exit;
    }

    $id = $_GET['id'] ?? null;
    $id !== null ? $controller->$action($id) : $controller->$action();
} catch (Throwable $e) {
    http_response_code(500);
    echo json_encode([
        'status' => 'error',
        'message' => $e->getMessage(),
        'file' => $e->getFile(),
        'line' => $e->getLine()
    ]);
}