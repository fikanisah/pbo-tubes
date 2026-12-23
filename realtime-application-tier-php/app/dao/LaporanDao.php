
<?php

require_once __DIR__ . '/../config/Database.php';

class LaporanDao
{
    private PDO $pdo;

    public function __construct(?PDO $pdo = null)
    {
        $this->pdo = $pdo ?? Database::getConnection();
    }

    public function getDetail(int $id): array
    {
        $sql = "SELECT
                    d.qty,
                    d.harga_jual,
                    d.sub_total,
                    h.nama_hidangan
                FROM transaksi_detail d
                LEFT JOIN hidangan h ON h.id = d.id_hidangan
                WHERE d.id_transaksi = ?
                LIMIT 100";

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute([$id]);

        return $stmt->fetchAll(PDO::FETCH_ASSOC);
    }

    public function getLaporan(
        string $keyword = '',
        string $tanggal = ''
    ): array {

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

        $params = [];

        if ($keyword !== '') {
            $sql .= " AND (
                        t.no_transaksi LIKE ?
                        OR p.keterangan LIKE ?
                        OR m.keterangan LIKE ?
                    )";

            $like = '%' . $keyword . '%';

            $params[] = $like;
            $params[] = $like;
            $params[] = $like;
        }

        if ($tanggal !== '') {
            $sql .= " AND t.tanggal = ?";
            $params[] = $tanggal;
        }

        $sql .= " ORDER BY
                    t.tanggal DESC,
                    t.waktu DESC,
                    t.id DESC
                  LIMIT 100";

        $stmt = $this->pdo->prepare($sql);
        $stmt->execute($params);

        return $stmt->fetchAll(PDO::FETCH_ASSOC);
    }
}
