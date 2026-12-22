<?php
header('Content-Type: application/json; charset=utf-8');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: GET, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type, Authorization');

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(204);
    exit;
}

require_once dirname(__DIR__, 2) . '/app/config/Database.php';

try {
    $pdo = Database::getConnection();

    $trxRow = $pdo->query(
        "SELECT
            COUNT(*) AS total_transaksi,
            COALESCE(SUM(total_bayar), 0) AS total_pendapatan
         FROM transaksi
         WHERE tanggal = CURDATE()"
    )->fetch(PDO::FETCH_ASSOC) ?: ['total_transaksi' => 0, 'total_pendapatan' => 0];

    $hidanganCount = (int)$pdo->query("SELECT COUNT(*) FROM hidangan")->fetchColumn();

    $totalStok = 0;
    try {
        $totalStok = (int)$pdo->query("SELECT COALESCE(SUM(stok), 0) FROM hidangan")->fetchColumn();
    } catch (Throwable $ignored) {
        $totalStok = 0;
    }

    $riwayat = [];
    try {
        $stmt = $pdo->query(
            "SELECT
                kode_transaksi AS no_transaksi,
                metode_pembayaran AS metode,
                total_bayar AS total
             FROM transaksi
             ORDER BY id DESC
             LIMIT 10"
        );
        $riwayat = $stmt ? $stmt->fetchAll(PDO::FETCH_ASSOC) : [];
    } catch (Throwable $ignored) {
        $riwayat = [];
    }

    $payload = [
        'total_transaksi'       => (int)$trxRow['total_transaksi'],
        'total_transaksi_masuk' => (int)$trxRow['total_transaksi'],
        'total_pendapatan'      => (float)$trxRow['total_pendapatan'],
        'total_hidangan'        => $hidanganCount,
        'total_stok'            => $totalStok,
        'riwayat'               => $riwayat,
    ];

    echo json_encode([
        'status'  => 'success',
        'message' => 'Data dashboard berhasil dimuat.',
        'data'    => $payload,
    ] + $payload, JSON_UNESCAPED_UNICODE);
} catch (Throwable $e) {
    error_log('dashboard api error: ' . $e->getMessage());
    http_response_code(500);
    echo json_encode([
        'status'  => 'error',
        'message' => 'Gagal mengambil data dashboard.',
    ], JSON_UNESCAPED_UNICODE);
}