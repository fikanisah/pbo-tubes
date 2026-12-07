<?php
error_reporting(E_ALL);
ini_set('display_errors', 1);

header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Origin: *");

require_once __DIR__ . '/app/config/Config.php';
require_once __DIR__ . '/app/config/Database.php';
require_once __DIR__ . '/app/core/Model.php';
require_once __DIR__ . '/app/core/Controller.php';

$coreApp = __DIR__ . '/app/core/App.php';
if (file_exists($coreApp)) {
    require_once $coreApp;
}

// --- SESUAIKAN DENGAN CONTROLLER & MODEL OXYGEN ---
// Contoh: tes HidanganController (ganti sesuai nama file/class yang ada)
$controllerName = $_GET['controller'] ?? 'HidanganController';
$controllerFile = __DIR__ . "/app/controllers/{$controllerName}.php";

// Jika ada model terkait yang tidak di-require otomatis di dalam controller, tambahkan di sini:
$optionalModels = [
    __DIR__ . '/app/models/Hidangan.php',
    __DIR__ . '/app/models/Kategori.php',
    __DIR__ . '/app/models/Transaksi.php',
    __DIR__ . '/app/models/Pengguna.php',
];
foreach ($optionalModels as $modelFile) {
    if (file_exists($modelFile)) {
        require_once $modelFile;
    }
}

if (!file_exists($controllerFile)) {
    http_response_code(404);
    echo json_encode([
        'status' => 'error',
        'message' => "Controller file tidak ditemukan: app/controllers/{$controllerName}.php"
    ]);
    exit;
}

require_once $controllerFile;

try {
    if (!class_exists($controllerName)) {
        throw new RuntimeException("Class '$controllerName' tidak ditemukan di {$controllerName}.php");
    }

    $controller = new $controllerName();
    $action = $_GET['action'] ?? 'index';

    if (!method_exists($controller, $action)) {
        http_response_code(404);
        echo json_encode([
            'status' => 'error',
            'message' => "Method '$action' tidak ditemukan di $controllerName",
            'available_methods' => get_class_methods($controller)
        ]);
        exit;
    }

    // Jika ada parameter id di query string, kirimkan jika method menerima argumen
    $id = $_GET['id'] ?? null;
    if ($id !== null) {
        $controller->$action($id);
    } else {
        $controller->$action();
    }
} catch (Throwable $e) {
    http_response_code(500);
    echo json_encode([
        'status' => 'error',
        'message' => $e->getMessage(),
        'file' => $e->getFile(),
        'line' => $e->getLine()
    ]);
}