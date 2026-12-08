<?php
require_once __DIR__ . '/../core/Model.php';

class Kategori extends Model {
    public function all(): array {
        return $this->db->query("SELECT * FROM kategori ORDER BY id DESC")->fetchAll();
    }

    public function create(array $data): array {
        $stmt = $this->db->prepare("INSERT INTO kategori (nama_kategori) VALUES (:nama_kategori)");
        $stmt->execute(['nama_kategori' => $data['nama_kategori'] ?? ($data['nama'] ?? '')]);
        $id = (int) $this->db->lastInsertId();

        $stmt = $this->db->prepare("SELECT * FROM kategori WHERE id = :id");
        $stmt->execute(['id' => $id]);
        return $stmt->fetch() ?: [];
    }

    public function update(int $id, array $data): ?array {
        $stmt = $this->db->prepare("UPDATE kategori SET nama_kategori = :nama_kategori WHERE id = :id");
        $stmt->execute([
            'id'            => $id,
            'nama_kategori' => $data['nama_kategori'] ?? ($data['nama'] ?? ''),
        ]);

        $fetch = $this->db->prepare("SELECT * FROM kategori WHERE id = :id");
        $fetch->execute(['id' => $id]);
        return $fetch->fetch() ?: null;
    }

    public function delete(int $id): bool {
        $stmt = $this->db->prepare("DELETE FROM kategori WHERE id = :id");
        return $stmt->execute(['id' => $id]) && $stmt->rowCount() > 0;
    }
}