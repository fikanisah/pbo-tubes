<?php

declare(strict_types=1);

header('Content-Type: application/json; charset=utf-8');

$baseDir = __DIR__;

$findFirst = static function (array $candidates): ?string {
    foreach ($candidates as $path) {
        if (is_file($path)) {
            return $path;
        }
    }
    return null;
};

try {
    $dbClassFile = $findFirst([
        $baseDir . '/../../config/Database.php',
        $baseDir . '/../config/Database.php',
        $baseDir . '/../../app/config/Database.php',
        $baseDir . '/../../src/config/Database.php',
    ]);

    $dbPdoFile = $findFirst([
        $baseDir . '/../../config/database.php',
        $baseDir . '/../config/database.php',
        $baseDir . '/../../app/config/database.php',
    ]);

    if ($dbClassFile !== null) {
        require_once $dbClassFile;
        $pdo = Database::getConnection();
    } elseif ($dbPdoFile !== null) {
        require_once $dbPdoFile;
    } else {
        throw new RuntimeException('File config/Database.php maupun config/database.php tidak ditemukan.');
    }

    $daoFile = $findFirst([
        $baseDir . '/../../dao/KategoriDao.php',
        $baseDir . '/../dao/KategoriDao.php',
        $baseDir . '/../../app/dao/KategoriDao.php',
        $baseDir . '/../../src/dao/KategoriDao.php',
    ]);
    $serviceFile = $findFirst([
        $baseDir . '/../../service/KategoriService.php',
        $baseDir . '/../service/KategoriService.php',
        $baseDir . '/../../app/service/KategoriService.php',
        $baseDir . '/../../src/service/KategoriService.php',
    ]);

    if ($daoFile === null || $serviceFile === null) {
        throw new RuntimeException('File KategoriDao.php atau KategoriService.php tidak ditemukan.');
    }

    require_once $daoFile;
    require_once $serviceFile;

    if (!isset($pdo) || !($pdo instanceof PDO)) {
        throw new RuntimeException('Koneksi database PDO tidak tersedia.');
    }

    $service = new KategoriService(new KategoriDao($pdo));
    $method = $_SERVER['REQUEST_METHOD'] ?? 'GET';
    $id = isset($_GET['id']) ? (int) $_GET['id'] : 0;

    $rawBody = file_get_contents('php://input');
    $body = json_decode($rawBody ?: '[]', true);
    if (!is_array($body)) {
        $body = [];
    }

    switch ($method) {
        case 'GET':
            echo json_encode(['status' => 'success', 'data' => $service->getAllCategories()]);
            break;
        case 'POST':
            $created = $service->createCategory($body);
            http_response_code(201);
            echo json_encode(['status' => 'success', 'message' => 'Kategori berhasil ditambahkan.', 'data' => $created]);
            break;
        case 'PUT':
            $updated = $service->updateCategory($id, $body);
            echo json_encode(['status' => 'success', 'message' => 'Kategori berhasil diperbarui.', 'data' => $updated]);
            break;
        case 'DELETE':
            $service->deleteCategory($id);
            echo json_encode(['status' => 'success', 'message' => 'Kategori berhasil dihapus.']);
            break;
        default:
            http_response_code(405);
            echo json_encode(['status' => 'error', 'message' => 'Method tidak diizinkan.']);
            break;
    }
} catch (InvalidArgumentException $e) {
    http_response_code(400);
    echo json_encode(['status' => 'error', 'message' => $e->getMessage()]);
} catch (Throwable $e) {
    http_response_code(500);
    echo json_encode(['status' => 'error', 'message' => $e->getMessage()]);
}