<?php

require_once __DIR__ . '/../config/Config.php';
require_once __DIR__ . '/../model/Transaksi.php';

if (!class_exists('Database')) { require_once dirname(__DIR__) . '/config/Database.php'; }

class TransaksiDao
{
private PDO $pdo;

    public function __construct(?PDO $pdo = null)
    {
        if ($pdo !== null) {
            $this->pdo = $pdo;
            return;
        }

        $this->pdo = Database::getConnection();
    }

    public function insert(Transaksi $trx): int
    {
        try {
            $this->pdo->beginTransaction();

            $sql = "INSERT INTO transaksi (
                        no_transaksi,
                        id_user,
                        id_kategori_penyajian,
                        id_metode_pembayaran,
                        total_transaksi,
                        total_biaya_layanan,
                        total_pajak_restoran,
                        total_bayar,
                        uang_kembali,
                        tanggal,
                        waktu
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            $stmt = $this->pdo->prepare($sql);

            $stmt->execute([
                $trx->no_transaksi,
                $trx->id_user,
                $trx->id_kategori_penyajian,
                $trx->id_metode_pembayaran,
                $trx->total_transaksi,
                $trx->total_biaya_layanan,
                $trx->total_pajak_restoran,
                $trx->total_bayar,
                $trx->uang_kembali,
                date('Y-m-d'),
                date('H:i:s')
            ]);

            $idTransaksi = (int) $this->pdo->lastInsertId();

            if (!empty($trx->items)) {

                $sqlDetail = "INSERT INTO transaksi_detail (
                                  id_transaksi,
                                  id_hidangan,
                                  qty,
                                  harga_jual,
                                  sub_total
                              ) VALUES (?, ?, ?, ?, ?)";

                $stmtDetail = $this->pdo->prepare($sqlDetail);

                foreach ($trx->items as $item) {

                    $qty = (int) $item['qty'];
                    $harga = (float) $item['harga_jual'];

                    $subtotal = $qty * $harga;

                    $stmtDetail->execute([
                        $idTransaksi,
                        $item['id_hidangan'],
                        $qty,
                        $harga,
                        $subtotal
                    ]);
                }
            }

            $this->pdo->commit();

            return $idTransaksi;

        } catch (Throwable $e) {

            if ($this->pdo->inTransaction()) {
                $this->pdo->rollBack();
            }

            throw $e;
        }
    }

    public function getAll(int $limit = 50): array
    {
        $sql = "SELECT *
                FROM transaksi
                ORDER BY id DESC
                LIMIT :limit";

        $stmt = $this->pdo->prepare($sql);

        $stmt->bindValue(':limit', $limit, PDO::PARAM_INT);

        $stmt->execute();

        return $stmt->fetchAll(PDO::FETCH_ASSOC);
    }

    public function getDetail(int $id): array
    {
        $sql = "SELECT
                    d.id,
                    d.id_transaksi,
                    d.id_hidangan,
                    h.nama_hidangan,
                    d.qty,
                    d.harga_jual,
                    d.sub_total
                FROM transaksi_detail d
                LEFT JOIN hidangan h
                    ON h.id = d.id_hidangan
                WHERE d.id_transaksi = ?";

        $stmt = $this->pdo->prepare($sql);

        $stmt->execute([$id]);

        return $stmt->fetchAll(PDO::FETCH_ASSOC);
    }
}