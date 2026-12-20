<?php

declare(strict_types=1);

final class KategoriDao
{
    private PDO $pdo;

    public function __construct(PDO $pdo)
    {
        $this->pdo = $pdo;
    }

    public function findAllWithCount(): array
    {
        $sql = "
            SELECT
                k.id,
                k.nama_kategori AS nama,
                COUNT(h.id) AS jumlah_menu
            FROM kategori k
            LEFT JOIN hidangan h ON h.id_kategori = k.id
            GROUP BY k.id, k.nama_kategori
            ORDER BY k.id ASC
        ";
        $stmt = $this->pdo->query($sql);
        return $stmt->fetchAll(PDO::FETCH_ASSOC);
    }

    public function findById(int $id): ?array
    {
        $stmt = $this->pdo->prepare("SELECT id, nama_kategori AS nama FROM kategori WHERE id = :id LIMIT 1");
        $stmt->execute([':id' => $id]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);
        return $row ?: null;
    }

    public function existsByName(string $nama, ?int $excludeId = null): bool
    {
        if ($excludeId !== null) {
            $stmt = $this->pdo->prepare("SELECT COUNT(*) FROM kategori WHERE LOWER(nama_kategori) = LOWER(:nama) AND id <> :id");
            $stmt->execute([':nama' => $nama, ':id' => $excludeId]);
        } else {
            $stmt = $this->pdo->prepare("SELECT COUNT(*) FROM kategori WHERE LOWER(nama_kategori) = LOWER(:nama)");
            $stmt->execute([':nama' => $nama]);
        }
        return (int) $stmt->fetchColumn() > 0;
    }

    public function create(string $nama): int
    {
        $stmt = $this->pdo->prepare("INSERT INTO kategori (nama_kategori) VALUES (:nama)");
        $stmt->execute([':nama' => $nama]);
        return (int) $this->pdo->lastInsertId();
    }

    public function update(int $id, string $nama): bool
    {
        $stmt = $this->pdo->prepare("UPDATE kategori SET nama_kategori = :nama WHERE id = :id");
        return $stmt->execute([':id' => $id, ':nama' => $nama]);
    }

    public function countMenusByKategoriId(int $id): int
    {
        $stmt = $this->pdo->prepare("SELECT COUNT(*) FROM hidangan WHERE id_kategori = :id");
        $stmt->execute([':id' => $id]);
        return (int) $stmt->fetchColumn();
    }

    public function delete(int $id): bool
    {
        $stmt = $this->pdo->prepare("DELETE FROM kategori WHERE id = :id");
        return $stmt->execute([':id' => $id]);
    }
}