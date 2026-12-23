<?php

require_once __DIR__ . '/../dao/HidanganDao.php';
require_once __DIR__ . '/WebSocketNotifier.php';

class HidanganService
{
    private HidanganDao $dao;

    public function __construct(?HidanganDao $dao = null)
    {
        $this->dao = $dao ?? new HidanganDao();
    }

    public function listMenus(): array
    {
        return $this->dao->findAll();
    }

    public function createMenu(array $input): array
    {
        $payload = $this->validateAndNormalize($input);
        $id = $this->dao->insert($payload);
        $menu = $this->dao->findById($id) ?? (['id' => $id] + $payload);

        WebSocketNotifier::notify('hidangan:created', $menu);
        return $menu;
    }

    public function updateMenu(int $id, array $input): ?array
    {
        if ($id <= 0 || !$this->dao->findById($id)) {
            return null;
        }
        $payload = $this->validateAndNormalize($input);
        $this->dao->update($id, $payload);
        $menu = $this->dao->findById($id);

        if ($menu !== null) {
            WebSocketNotifier::notify('hidangan:updated', $menu);
        }
        return $menu;
    }

    public function deleteMenu(int $id): bool
    {
        if ($id <= 0 || !$this->dao->findById($id)) {
            return false;
        }
        $deleted = $this->dao->delete($id);
        if ($deleted) {
            WebSocketNotifier::notify('hidangan:deleted', ['id' => $id]);
        }
        return $deleted;
    }

    private function validateAndNormalize(array $input): array
    {
        $nama = trim((string) ($input['nama'] ?? $input['nama_hidangan'] ?? ''));
        $kategori = trim((string) ($input['kategori'] ?? ''));
        $hargaDasar = (float) ($input['harga_dasar'] ?? 0);
        $hargaPromoRaw = $input['harga_promo'] ?? null;
        $status = (string) ($input['status'] ?? 'Aktif');
        $active = (in_array(strtolower($status), ['0', 'nonaktif', 'inactive', 'false'], true)) ? 0 : 1;

        if ($nama === '') {
            throw new InvalidArgumentException('Nama menu wajib diisi.');
        }
        if ($kategori === '' || $kategori === 'Pilih kategori') {
            throw new InvalidArgumentException('Kategori wajib dipilih.');
        }
        if ($hargaDasar < 0) {
            throw new InvalidArgumentException('Harga dasar tidak boleh negatif.');
        }

        $hargaPromo = null;
        if ($hargaPromoRaw !== null && $hargaPromoRaw !== '') {
            $p = (float) $hargaPromoRaw;
            if ($p > 0) {
                if ($hargaDasar > 0 && $p >= $hargaDasar) {
                    throw new InvalidArgumentException('Harga promo harus lebih kecil dari harga dasar.');
                }
                $hargaPromo = $p;
            }
        }

        $idKategori = isset($input['id_kategori']) && is_numeric($input['id_kategori'])
            ? (int) $input['id_kategori']
            : $this->dao->resolveKategoriId($kategori);

        return [
            'id_kategori'   => $idKategori,
            'nama_hidangan' => $nama,
            'harga_dasar'   => $hargaDasar,
            'harga_promo'   => $hargaPromo,
            'active'        => $active,
        ];
    }
}