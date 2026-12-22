<?php

ini_set('display_errors', 0);
ini_set('log_errors', 1);

header('Content-Type: application/json; charset=utf-8');

require_once __DIR__ . '/../../app/config/Database.php';

try {
    $pdo = Database::getConnection();

    // Baca data secara bertahap agar lebih hemat memori
    $pdo->setAttribute(PDO::MYSQL_ATTR_USE_BUFFERED_QUERY, false);

    $id = $_GET['id'] ?? '';
    $q = trim($_GET['q'] ?? '');
    $tanggal = trim($_GET['tanggal'] ?? '');

    $params = [];

    // DETAIL STRUK
    if ($id !== '') {

        $sql = "SELECT
                    d.qty,
                    d.harga_jual,
                    d.sub_total,
                    h.nama_hidangan
                FROM transaksi_detail d
                LEFT JOIN hidangan h
                    ON h.id = d.id_hidangan
                WHERE d.id_transaksi = ?";

        $params[] = $id;

    } else {

        // SEMUA TRANSAKSI
        $sql = "SELECT
                    t.id,
                    t.no_transaksi,
                    t.tanggal,
                    t.waktu,
                    p.keterangan AS penyajian,
                    m.keterangan AS metode,
                    t.total_transaksi,
                    t.total_biaya_layanan,
                    t.total_pajak_restoran,
                    t.total_bayar,
                    t.uang_kembali
                FROM transaksi t
                LEFT JOIN kategori_penyajian p
                    ON p.id = t.id_kategori_penyajian
                LEFT JOIN metode_pembayaran m
                    ON m.id = t.id_metode_pembayaran
                WHERE 1=1";

        // PENCARIAN
        if ($q !== '') {

            $sql .= " AND (
                        t.no_transaksi LIKE ?
                        OR p.keterangan LIKE ?
                        OR m.keterangan LIKE ?
                      )";

            $keyword = '%' . $q . '%';

            $params[] = $keyword;
            $params[] = $keyword;
            $params[] = $keyword;
        }

        // FILTER TANGGAL
        if ($tanggal !== '') {
            $sql .= " AND t.tanggal = ?";
            $params[] = $tanggal;
        }

        $sql .= " ORDER BY
                    t.tanggal DESC,
                    t.waktu DESC,
                    t.id DESC";
    }

    $stmt = $pdo->prepare($sql);
    $stmt->execute($params);

    echo '{"success":true,"data":[';

    $first = true;

    while ($row = $stmt->fetch(PDO::FETCH_ASSOC)) {

        if (!$first) {
            echo ',';
        }

        echo json_encode(
            $row,
            JSON_UNESCAPED_UNICODE |
            JSON_INVALID_UTF8_SUBSTITUTE
        );

        $first = false;
    }

    echo ']}';

    $stmt->closeCursor();

} catch (Throwable $e) {

    http_response_code(500);

    echo json_encode([
        'success' => false,
        'message' => $e->getMessage()
    ]);
}