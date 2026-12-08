<?php
require_once __DIR__ . '/../core/Model.php';

class Transaksi extends Model {
    public function recent(int $limit = 100): array {
        $stmt = $this->db->prepare("
            SELECT t.*, u.nama AS nama_kasir, mp.nama_metode
            FROM transaksi t
            LEFT JOIN user u ON t.id_user = u.id
            LEFT JOIN metode_pembayaran mp ON t.id_metode_pembayaran = mp.id
            ORDER BY t.id DESC
            LIMIT :limit
        ");
        $stmt->bindValue(':limit', $limit, PDO::PARAM_INT);
        $stmt->execute();
        return $stmt->fetchAll();
    }

    public function createWithDetails(array $payload): array {
        $items = $payload['items'] ?? $payload['details'] ?? [];
        $total = 0;

        foreach ($items as $item) {
            $qty = (int) ($item['qty'] ?? $item['jumlah'] ?? 1);
            $price = (float) ($item['harga_satuan'] ?? $item['harga'] ?? 0);
            $total += ($qty * $price);
        }

        if ($total <= 0 && isset($payload['total_harga'])) {
            $total = (float) $payload['total_harga'];
        }

        $this->db->beginTransaction();
        try {
            $stmt = $this->db->prepare("
                INSERT INTO transaksi (id_user, id_metode_pembayaran, total_harga, status, created_at)
                VALUES (:id_user, :id_metode_pembayaran, :total_harga, :status, NOW())
            ");
            $stmt->execute([
                'id_user'              => $payload['id_user'] ?? null,
                'id_metode_pembayaran' => $payload['id_metode_pembayaran'] ?? 1,
                'total_harga'          => $total,
                'status'               => $payload['status'] ?? 'PAID',
            ]);
            $transaksiId = (int) $this->db->lastInsertId();

            if (!empty($items)) {
                $detailStmt = $this->db->prepare("
                    INSERT INTO transaksi_detail (id_transaksi, id_hidangan, qty, harga_satuan, subtotal)
                    VALUES (:id_transaksi, :id_hidangan, :qty, :harga_satuan, :subtotal)
                ");
                foreach ($items as $item) {
                    $qty = (int) ($item['qty'] ?? $item['jumlah'] ?? 1);
                    $price = (float) ($item['harga_satuan'] ?? $item['harga'] ?? 0);
                    $detailStmt->execute([
                        'id_transaksi' => $transaksiId,
                        'id_hidangan'  => $item['id_hidangan'] ?? $item['id'] ?? null,
                        'qty'          => $qty,
                        'harga_satuan' => $price,
                        'subtotal'     => $qty * $price,
                    ]);
                }
            }

            $this->db->commit();

            $fetch = $this->db->prepare("SELECT * FROM transaksi WHERE id = :id");
            $fetch->execute(['id' => $transaksiId]);
            return $fetch->fetch() ?: ['id' => $transaksiId, 'total_harga' => $total];
        } catch (Throwable $e) {
            $this->db->rollBack();
            throw $e;
        }
    }
}