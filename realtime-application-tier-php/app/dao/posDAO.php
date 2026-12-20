<?php

require_once __DIR__ . '/../models/Transaksi.php';

class PosDAO {
    private PDO $pdo;

    public function __construct(PDO $pdo) {
        $this->pdo = $pdo;
    }

    public function getAllMenus(): array {
        $sql = "SELECT id, nama_menu, kategori, harga_normal, harga_promo, aktif
                FROM menus
                WHERE aktif = 1
                ORDER BY id ASC";
        $stmt = $this->pdo->query($sql);
        return $stmt->fetchAll(PDO::FETCH_ASSOC);
    }

    public function getDashboardSummary(): array {
        $sql = "SELECT
                    COUNT(*) AS total_transaksi_masuk,
                    COALESCE(SUM(total_harga), 0) AS total_pendapatan
                FROM transaksi
                WHERE DATE(created_at) = CURDATE()";
        $stmt = $this->pdo->query($sql);
        $row = $stmt->fetch(PDO::FETCH_ASSOC) ?: [];

        return [
            'total_transaksi_masuk' => (int)($row['total_transaksi_masuk'] ?? 0),
            'total_pendapatan'        => (int)($row['total_pendapatan'] ?? 0),
        ];
    }

    public function getTodayTransactions(int $limit = 30): array {
        $sql = "SELECT
                    id,
                    no_transaksi,
                    DATE_FORMAT(created_at, '%H:%i') AS waktu,
                    penyajian,
                    metode_bayar,
                    subtotal,
                    biaya_layanan,
                    pajak_restoran,
                    total_harga,
                    uang_bayar,
                    kembalian
                FROM transaksi
                WHERE DATE(created_at) = CURDATE()
                ORDER BY id DESC
                LIMIT :limit";
        $stmt = $this->pdo->prepare($sql);
        $stmt->bindValue(':limit', $limit, PDO::PARAM_INT);
        $stmt->execute();
        return $stmt->fetchAll(PDO::FETCH_ASSOC);
    }

    public function getTransactionDetail(int $transaksiId): ?array {
        $stmt = $this->pdo->prepare("SELECT * FROM transaksi WHERE id = :id LIMIT 1");
        $stmt->execute([':id' => $transaksiId]);
        $trx = $stmt->fetch(PDO::FETCH_ASSOC);
        if (!$trx) {
            return null;
        }

        $itemStmt = $this->pdo->prepare(
            "SELECT nama_menu, harga_satuan, qty, subtotal_item
             FROM transaksi_detail
             WHERE transaksi_id = :id"
        );
        $itemStmt->execute([':id' => $transaksiId]);
        $trx['items'] = $itemStmt->fetchAll(PDO::FETCH_ASSOC);
        return $trx;
    }

    public function insertTransaction(Transaksi $trx): int {
        $this->pdo->beginTransaction();
        try {
            $sql = "INSERT INTO transaksi (
                        no_transaksi, penyajian, metode_bayar,
                        subtotal, biaya_layanan, pajak_restoran,
                        total_harga, uang_bayar, kembalian, created_at
                    ) VALUES (
                        :no_trx, :penyajian, :metode,
                        :subtotal, :layanan, :pajak,
                        :total, :bayar, :kembali, NOW()
                    )";
            $stmt = $this->pdo->prepare($sql);
            $stmt->execute([
                ':no_trx'    => $trx->noTransaksi,
                ':penyajian' => $trx->penyajian,
                ':metode'    => $trx->metodeBayar,
                ':subtotal'  => $trx->subtotal,
                ':layanan'   => $trx->biayaLayanan,
                ':pajak'     => $trx->pajakRestoran,
                ':total'     => $trx->totalHarga,
                ':bayar'     => $trx->uangBayar,
                ':kembali'   => $trx->kembalian,
            ]);

            $trxId = (int)$this->pdo->lastInsertId();

            $detailStmt = $this->pdo->prepare(
                "INSERT INTO transaksi_detail (
                    transaksi_id, nama_menu, harga_satuan, qty, subtotal_item
                 ) VALUES (:trx_id, :nama, :harga, :qty, :sub_item)"
            );

            foreach ($trx->items as $item) {
                $qty = (int)($item['qty'] ?? 0);
                $harga = (int)($item['harga_satuan'] ?? 0);
                $subItem = (int)($item['subtotal_item'] ?? ($harga * $qty));

                $detailStmt->execute([
                    ':trx_id'   => $trxId,
                    ':nama'     => (string)($item['nama_menu'] ?? ''),
                    ':harga'    => $harga,
                    ':qty'      => $qty,
                    ':sub_item' => $subItem,
                ]);
            }

            $this->pdo->commit();
            return $trxId;
        } catch (Throwable $e) {
            $this->pdo->rollBack();
            throw $e;
        }
    }
}