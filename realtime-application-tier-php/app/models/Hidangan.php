<?php
require_once __DIR__ . '/../core/Model.php';

class Hidangan extends Model {
    public function all(): array {
        $stmt = $this->db->query("
            SELECT h.*, k.nama_kategori
            FROM hidangan h
            LEFT JOIN kategori k ON h.id_kategori = k.id
            ORDER BY h.id DESC
        ");
        return $stmt->fetchAll();
    }

    public function find(int $id): ?array {
        $stmt = $this->db->prepare("SELECT * FROM hidangan WHERE id = :id LIMIT 1");
        $stmt->execute(['id' => $id]);
        $row = $stmt->fetch();
        return $row ?: null;
    }

    public function create(array $data): array {
        $stmt = $this->db->prepare("
            INSERT INTO hidangan (id_kategori, nama_hidangan, harga_dasar, active)
            VALUES (:id_kategori, :nama_hidangan, :harga_dasar, :active)
        ");
        $stmt->execute([
            'id_kategori'   => $data['id_kategori'] ?? null,
            'nama_hidangan' => $data['nama_hidangan'] ?? ($data['nama'] ?? ''),
            'harga_dasar'   => $data['harga_dasar'] ?? ($data['harga'] ?? 0),
            'active'        => isset($data['active']) ? (int) (bool) $data['active'] : 1,
        ]);

        return $this->find((int) $this->db->lastInsertId()) ?? [];
    }

    public function update(int $id, array $data): ?array {
        $current = $this->find($id);
        if (!$current) {
            return null;
        }

        $stmt = $this->db->prepare("
            UPDATE hidangan
            SET id_kategori   = :id_kategori,
                nama_hidangan = :nama_hidangan,
                harga_dasar   = :harga_dasar,
                active        = :active
            WHERE id = :id
        ");
        $stmt->execute([
            'id'            => $id,
            'id_kategori'   => $data['id_kategori'] ?? $current['id_kategori'],
            'nama_hidangan' => $data['nama_hidangan'] ?? ($data['nama'] ?? $current['nama_hidangan']),
            'harga_dasar'   => $data['harga_dasar'] ?? ($data['harga'] ?? $current['harga_dasar']),
            'active'        => isset($data['active']) ? (int) (bool) $data['active'] : (int) $current['active'],
        ]);

        return $this->find($id);
    }

    public function delete(int $id): bool {
        $stmt = $this->db->prepare("DELETE FROM hidangan WHERE id = :id");
        return $stmt->execute(['id' => $id]) && $stmt->rowCount() > 0;
    }
}