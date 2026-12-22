<?php

class PosDao
{
    private PDO $pdo;

    public function __construct(PDO $pdo)
    {
        $this->pdo = $pdo;
        $this->pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
    }

    public function getRingkasanHariIni(): array
    {
        $sqlTrans = "SELECT
                        COUNT(*) AS total_transaksi,
                        COALESCE(SUM(total), 0) AS total_pendapatan
                     FROM transaksi
                     WHERE DATE(created_at) = CURDATE()";
        $rowTrans = $this->pdo->query($sqlTrans)->fetch(PDO::FETCH_ASSOC) ?: [];

        $totalStok = $this->hitungTotalStok();

        return [
            'total_transaksi'  => (int) ($rowTrans['total_transaksi'] ?? 0),
            'total_pendapatan' => (float) ($rowTrans['total_pendapatan'] ?? 0),
            'total_stok'       => $totalStok,
        ];
    }

    public function hitungTotalStok(): int
    {
        // Mendukung tabel 'hidangan' maupun 'bahan_baku' jika ada di skema oxygen_coffee_db
        try {
            $stmt = $this->pdo->query("SELECT COALESCE(SUM(stok), 0) AS total_stok FROM hidangan");
            $row  = $stmt->fetch(PDO::FETCH_ASSOC);
            return (int) ($row['total_stok'] ?? 0);
        } catch (Throwable $e) {
            return 0;
        }
    }

    public function getRiwayatHariIni(int $limit = 50): array
    {
        $sql = "SELECT
                    t.id,
                    t.no_transaksi,
                    DATE_FORMAT(t.created_at, '%H:%i') AS waktu,
                    COALESCE(k.nama_kategori, t.penyajian) AS penyajian,
                    COALESCE(m.nama_metode, t.metode_pembayaran) AS metode,
                    t.subtotal,
                    t.biaya_layanan,
                    t.pajak,
                    t.total,
                    t.bayar,
                    t.kembalian
                FROM transaksi t
                LEFT JOIN kategori_penyajian k ON k.id = t.kategori_penyajian_id
                LEFT JOIN metode_pembayaran m ON m.id = t.metode_pembayaran_id
                WHERE DATE(t.created_at) = CURDATE()
                ORDER BY t.created_at DESC
                LIMIT :limit";
        $stmt = $this->pdo->prepare($sql);
        $stmt->bindValue(':limit', $limit, PDO::PARAM_INT);
        $stmt->execute();

        return $stmt->fetchAll(PDO::FETCH_ASSOC);
    }

    public function getAllHidangan(?string $keyword = null): array
    {
        $sql = "SELECT
                    h.id,
                    h.nama_hidangan,
                    COALESCE(kh.nama_kategori, 'Coffee') AS kategori,
                    h.harga,
                    h.harga_promo,
                    h.aktif_promo,
                    COALESCE(h.stok, 0) AS stok
                FROM hidangan h
                LEFT JOIN kategori_hidangan kh ON kh.id = h.kategori_hidangan_id";

        if ($keyword !== null && trim($keyword) !== '') {
            $sql .= " WHERE h.nama_hidangan LIKE :kw";
            $stmt = $this->pdo->prepare($sql . " ORDER BY h.nama_hidangan ASC");
            $stmt->execute([':kw' => '%' . trim($keyword) . '%']);
            return $stmt->fetchAll(PDO::FETCH_ASSOC);
        }

        return $this->pdo->query($sql . " ORDER BY h.nama_hidangan ASC")->fetchAll(PDO::FETCH_ASSOC);
    }

    public function getHidanganById(int $id): ?array
    {
        $stmt = $this->pdo->prepare(
            "SELECT id, nama_hidangan, harga, harga_promo, aktif_promo, COALESCE(stok, 0) AS stok
             FROM hidangan WHERE id = :id LIMIT 1"
        );
        $stmt->execute([':id' => $id]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        return $row ?: null;
    }

    public function insertTransaksi(array $header, array $items): int
    {
        $this->pdo->beginTransaction();
        try {
            $sql = "INSERT INTO transaksi (
                        no_transaksi, penyajian, metode_pembayaran,
                        subtotal, biaya_layanan, pajak, total, bayar, kembalian, created_at
                    ) VALUES (
                        :no_transaksi, :penyajian, :metode_pembayaran,
                        :subtotal, :biaya_layanan, :pajak, :total, :bayar, :kembalian, NOW()
                    )";
            $stmt = $this->pdo->prepare($sql);
            $stmt->execute([
                ':no_transaksi'      => $header['no_transaksi'],
                ':penyajian'         => $header['penyajian'],
                ':metode_pembayaran' => $header['metode_pembayaran'],
                ':subtotal'          => $header['subtotal'],
                ':biaya_layanan'     => $header['biaya_layanan'],
                ':pajak'             => $header['pajak'],
                ':total'             => $header['total'],
                ':bayar'             => $header['bayar'],
                ':kembalian'         => $header['kembalian'],
            ]);

            $transaksiId = (int) $this->pdo->lastInsertId();

            $stmtDetail = $this->pdo->prepare(
                "INSERT INTO transaksi_detail (
                    transaksi_id, hidangan_id, nama_item, qty, harga_satuan, subtotal
                 ) VALUES (
                    :transaksi_id, :hidangan_id, :nama_item, :qty, :harga_satuan, :subtotal
                 )"
            );

            $stmtStok = $this->pdo->prepare(
                "UPDATE hidangan SET stok = GREATEST(0, COALESCE(stok, 0) - :qty) WHERE id = :id"
            );

            foreach ($items as $item) {
                $stmtDetail->execute([
                    ':transaksi_id' => $transaksiId,
                    ':hidangan_id'  => $item['hidangan_id'],
                    ':nama_item'    => $item['nama_item'],
                    ':qty'          => $item['qty'],
                    ':harga_satuan' => $item['harga_satuan'],
                    ':subtotal'     => $item['subtotal'],
                ]);

                // Kurangi stok secara aman jika kolom stok tersedia
                try {
                    $stmtStok->execute([
                        ':qty' => $item['qty'],
                        ':id'  => $item['hidangan_id'],
                    ]);
                } catch (Throwable $ignored) {
                }
            }

            $this->pdo->commit();
            return $transaksiId;
        } catch (Throwable $e) {
            $this->pdo->rollBack();
            throw $e;
        }
    }
}