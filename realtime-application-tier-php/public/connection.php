<?php
header('Content-Type: application/json; charset=utf-8');
require_once __DIR__ . '/../app/config/Database.php';

try {
    $pdo = Database::getConnection();
    $dbName = $pdo->query("SELECT DATABASE()")->fetchColumn();
    $tables = $pdo->query("SHOW TABLES")->fetchAll(PDO::FETCH_COLUMN);

    echo json_encode([
        'status'   => 'ok',
        'message'  => 'Koneksi ke database berhasil',
        'database' => $dbName,
        'tables'   => $tables,
    ], JSON_PRETTY_PRINT);
} catch (Throwable $e) {
    http_response_code(500);
    echo json_encode([
        'status'  => 'error',
        'message' => $e->getMessage(),
    ], JSON_PRETTY_PRINT);
}