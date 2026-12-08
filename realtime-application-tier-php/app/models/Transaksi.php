<?php
require_once __DIR__ . '/../core/Model.php';

class Transaksi extends Model {

    // Mengambil daftar transaksi
    public function recent(int $limit = 100): array {
        $stmt = $this->db->prepare("
            SELECT t.*, u.nama AS nama_kasir
            FROM transaksi t
            LEFT JOIN user u ON t.id_user = u.id
            ORDER BY t.id DESC
            LIMIT :limit
        ");

        $stmt->bindValue(':limit', $limit, PDO::PARAM_INT);
        $stmt->execute();

        return $stmt->fetchAll();
    }

    // Menyimpan transaksi beserta detail hidangan
    public function createWithDetails(array $payload): array {

        $items = $payload['items'] ?? $payload['details'] ?? [];

        if (empty($items)) {
            throw new InvalidArgumentException(
                'Detail hidangan transaksi belum diisi.'
            );
        }

        $total = 0;

        foreach ($items as $item) {
            $qty = (int) ($item['qty'] ?? $item['jumlah'] ?? 1);
            $price = (float) ($item['harga_jual'] ?? $item['harga_satuan'] ?? $item['harga'] ?? 0);

            if ($qty <= 0 || $price < 0) {
                throw new InvalidArgumentException(
                    'Jumlah atau harga hidangan tidak valid.'
                );
            }

            $total += $qty * $price;
        }

        $biayaLayanan = (float) ($payload['total_biaya_layanan'] ?? 0);
        $pajak = (float) ($payload['total_pajak_restoran'] ?? 0);
        $totalBayar = $total + $biayaLayanan + $pajak;

        $uangDibayar = (float) ($payload['uang_dibayar'] ?? $totalBayar);

        if ($uangDibayar < $totalBayar) {
            throw new InvalidArgumentException(
                'Uang pembayaran kurang.'
            );
        }

        $this->db->beginTransaction();

        try {
            $noTransaksi = $payload['no_transaksi']
                ?? 'TRX-' . date('YmdHis') . random_int(100, 999);

            $tanggal = $payload['tanggal'] ?? date('Y-m-d');
            $waktu = $payload['waktu'] ?? date('H:i:s');

            $stmt = $this->db->prepare("
                INSERT INTO transaksi (
                    no_transaksi,
                    tanggal,
                    waktu,
                    id_user,
                    id_kategori_penyajian,
                    id_metode_pembayaran,
                    total_transaksi,
                    total_biaya_layanan,
                    total_pajak_restoran,
                    total_bayar,
                    uang_kembali,
                    laba_kotor
                ) VALUES (
                    :no_transaksi,
                    :tanggal,
                    :waktu,
                    :id_user,
                    :id_kategori_penyajian,
                    :id_metode_pembayaran,
                    :total_transaksi,
                    :total_biaya_layanan,
                    :total_pajak_restoran,
                    :total_bayar,
                    :uang_kembali,
                    :laba_kotor
                )
            ");

            $stmt->execute([
                'no_transaksi' => $noTransaksi,
                'tanggal' => $tanggal,
                'waktu' => $waktu,
                'id_user' => $payload['id_user'] ?? null,
                'id_kategori_penyajian' => $payload['id_kategori_penyajian'] ?? 1,
                'id_metode_pembayaran' => $payload['id_metode_pembayaran'] ?? 1,
                'total_transaksi' => $total,
                'total_biaya_layanan' => $biayaLayanan,
                'total_pajak_restoran' => $pajak,
                'total_bayar' => $totalBayar,
                'uang_kembali' => $uangDibayar - $totalBayar,
                'laba_kotor' => $total
            ]);

            $transaksiId = (int) $this->db->lastInsertId();

            $detailStmt = $this->db->prepare("
                INSERT INTO transaksi_detail (
                    id_transaksi,
                    id_hidangan,
                    harga_jual,
                    qty,
                    sub_total
                ) VALUES (
                    :id_transaksi,
                    :id_hidangan,
                    :harga_jual,
                    :qty,
                    :sub_total
                )
            ");

            foreach ($items as $item) {
                $qty = (int) ($item['qty'] ?? $item['jumlah'] ?? 1);
                $price = (float) ($item['harga_jual'] ?? $item['harga_satuan'] ?? $item['harga'] ?? 0);

                $detailStmt->execute([
                    'id_transaksi' => $transaksiId,
                    'id_hidangan' => $item['id_hidangan'] ?? $item['id'] ?? null,
                    'harga_jual' => $price,
                    'qty' => $qty,
                    'sub_total' => $qty * $price
                ]);
            }

            $this->db->commit();

            $fetch = $this->db->prepare("
                SELECT * FROM transaksi WHERE id = :id
            ");

            $fetch->execute(['id' => $transaksiId]);

            return $fetch->fetch();

        } catch (Throwable $e) {
            if ($this->db->inTransaction()) {
                $this->db->rollBack();
            }

            throw $e;
        }
    }
}
