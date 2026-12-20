<?php

require_once __DIR__ . '/../config/Database.php';

class HidanganDao {
    private PDO $db;

    public function __construct(?PDO $db = null) {
        $this->db = $db ?? Database::connect();
    }

    private function hasHargaPromoColumn(): bool {
        static $hasCol = null;
        if ($hasCol !== null) {
            return $hasCol;
        }
        $stmt = $this->db->query("SHOW COLUMNS FROM hidangan LIKE 'harga_promo'");
        $hasCol = (bool) $stmt->fetch(PDO::FETCH_ASSOC);
        return $hasCol;
    }

    public function findAll(): array {
        $promoSelect = $this->hasHargaPromoColumn() ? 'h.harga_promo' : 'NULL AS harga_promo';

        $sql = "SELECT
                    h.id,
                    h.nama_hidangan AS nama,
                    COALESCE(k.nama_kategori, CONCAT('Kategori #', h.id_kategori)) AS kategori,
                    h.id_kategori,
                    h.harga_dasar,
                    {$promoSelect},
                    CASE WHEN h.active = 1 THEN 'Aktif' ELSE 'Nonaktif' END AS status
                FROM hidangan h
                LEFT JOIN kategori k ON k.id = h.id_kategori
                ORDER BY h.id ASC";

        $stmt = $this->db->query($sql);
        return $stmt->fetchAll(PDO::FETCH_ASSOC);
    }

    public function findById(int $id): ?array {
        $promoSelect = $this->hasHargaPromoColumn() ? 'h.harga_promo' : 'NULL AS harga_promo';

        $sql = "SELECT
                    h.id,
                    h.nama_hidangan AS nama,
                    COALESCE(k.nama_kategori, CONCAT('Kategori #', h.id_kategori)) AS kategori,
                    h.id_kategori,
                    h.harga_dasar,
                    {$promoSelect},
                    CASE WHEN h.active = 1 THEN 'Aktif' ELSE 'Nonaktif' END AS status
                FROM hidangan h
                LEFT JOIN kategori k ON k.id = h.id_kategori
                WHERE h.id = :id";

        $stmt = $this->db->prepare($sql);
        $stmt->execute([':id' => $id]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        return $row ?: null;
    }

    public function resolveKategoriId(string $kategori): int {
        if (ctype_digit($kategori)) {
            return (int) $kategori;
        }

        $stmt = $this->db->prepare("SELECT id FROM kategori WHERE LOWER(nama_kategori) = LOWER(:nama) LIMIT 1");
        $stmt->execute([':nama' => $kategori]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        if ($row) {
            return (int) $row['id'];
        }

        $stmt = $this->db->query("SELECT id FROM kategori ORDER BY id ASC LIMIT 1");
        $first = $stmt->fetch(PDO::FETCH_ASSOC);
        return $first ? (int) $first['id'] : 1;
    }

    public function insert(array $data): int {
        if ($this->hasHargaPromoColumn()) {
            $stmt = $this->db->prepare(
                "INSERT INTO hidangan (id_kategori, nama_hidangan, harga_dasar, harga_promo, active)
                 VALUES (:id_kategori, :nama_hidangan, :harga_dasar, :harga_promo, :active)"
            );
            $stmt->execute([
                ':id_kategori'   => $data['id_kategori'],
                ':nama_hidangan' => $data['nama_hidangan'],
                ':harga_dasar'   => $data['harga_dasar'],
                ':harga_promo'   => $data['harga_promo'],
                ':active'        => $data['active'],
            ]);
        } else {
            $stmt = $this->db->prepare(
                "INSERT INTO hidangan (id_kategori, nama_hidangan, harga_dasar, active)
                 VALUES (:id_kategori, :nama_hidangan, :harga_dasar, :active)"
            );
            $stmt->execute([
                ':id_kategori'   => $data['id_kategori'],
                ':nama_hidangan' => $data['nama_hidangan'],
                ':harga_dasar'   => $data['harga_dasar'],
                ':active'        => $data['active'],
            ]);
        }

        return (int) $this->db->lastInsertId();
    }

    public function update(int $id, array $data): bool {
        if ($this->hasHargaPromoColumn()) {
            $stmt = $this->db->prepare(
                "UPDATE hidangan
                 SET id_kategori = :id_kategori,
                     nama_hidangan = :nama_hidangan,
                     harga_dasar = :harga_dasar,
                     harga_promo = :harga_promo,
                     active = :active
                 WHERE id = :id"
            );
            return $stmt->execute([
                ':id'            => $id,
                ':id_kategori'   => $data['id_kategori'],
                ':nama_hidangan' => $data['nama_hidangan'],
                ':harga_dasar'   => $data['harga_dasar'],
                ':harga_promo'   => $data['harga_promo'],
                ':active'        => $data['active'],
            ]);
        }

        $stmt = $this->db->prepare(
            "UPDATE hidangan
             SET id_kategori = :id_kategori,
                 nama_hidangan = :nama_hidangan,
                 harga_dasar = :harga_dasar,
                 active = :active
             WHERE id = :id"
        );
        return $stmt->execute([
            ':id'            => $id,
            ':id_kategori'   => $data['id_kategori'],
            ':nama_hidangan' => $data['nama_hidangan'],
            ':harga_dasar'   => $data['harga_dasar'],
            ':active'        => $data['active'],
        ]);
    }

    public function delete(int $id): bool {
        $stmt = $this->db->prepare("DELETE FROM hidangan WHERE id = :id");
        return $stmt->execute([':id' => $id]);
    }
}