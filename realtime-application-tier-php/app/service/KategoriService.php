<?php

declare(strict_types=1);

require_once __DIR__ . '/../dao/KategoriDao.php';
require_once __DIR__ . '/WebSocketNotifier.php';

final class KategoriService
{
    private KategoriDao $dao;

    public function __construct(KategoriDao $dao)
    {
        $this->dao = $dao;
    }

    public function getAllCategories(): array
    {
        $rows = $this->dao->findAllWithCount();
        return array_map(static fn(array $r): array => [
            'id' => (int) $r['id'],
            'nama' => (string) $r['nama'],
            'jumlah_menu' => (int) $r['jumlah_menu'],
        ], $rows);
    }

    public function createCategory(array $input): array
    {
        $nama = trim((string) ($input['nama'] ?? ''));
        if ($nama === '') {
            throw new InvalidArgumentException('Nama kategori wajib diisi.');
        }

        if ($this->dao->existsByName($nama)) {
            throw new RuntimeException('Nama kategori sudah terdaftar.');
        }

        $id = $this->dao->create($nama);
        $created = ['id' => $id, 'nama' => $nama, 'jumlah_menu' => 0];

        WebSocketNotifier::notify('kategori:created', $created);
        return $created;
    }

    public function updateCategory(int $id, array $input): array
    {
        if ($id <= 0) {
            throw new InvalidArgumentException('ID kategori tidak valid.');
        }

        $existing = $this->dao->findById($id);
        if ($existing === null) {
            throw new RuntimeException('Kategori tidak ditemukan.');
        }

        $nama = trim((string) ($input['nama'] ?? ''));
        if ($nama === '') {
            throw new InvalidArgumentException('Nama kategori wajib diisi.');
        }

        if ($this->dao->existsByName($nama, $id)) {
            throw new RuntimeException('Nama kategori sudah terdaftar.');
        }

        $this->dao->update($id, $nama);
        $updated = [
            'id' => $id,
            'nama' => $nama,
            'jumlah_menu' => $this->dao->countMenusByKategoriId($id),
        ];

        WebSocketNotifier::notify('kategori:updated', $updated);
        return $updated;
    }

    public function deleteCategory(int $id): void
    {
        if ($id <= 0) {
            throw new InvalidArgumentException('ID kategori tidak valid.');
        }

        $existing = $this->dao->findById($id);
        if ($existing === null) {
            throw new RuntimeException('Kategori tidak ditemukan.');
        }

        $usedCount = $this->dao->countMenusByKategoriId($id);
        if ($usedCount > 0) {
            throw new RuntimeException("Kategori tidak bisa dihapus karena masih dipakai {$usedCount} menu.");
        }

        $this->dao->delete($id);
        WebSocketNotifier::notify('kategori:deleted', ['id' => $id]);
    }
}