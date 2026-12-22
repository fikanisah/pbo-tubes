<?php

require_once __DIR__ . '/../dao/TransaksiDao.php';
require_once __DIR__ . '/../model/Transaksi.php';
require_once __DIR__ . '/WebSocketNotifier.php';

class TransaksiService {
    private TransaksiDao $dao;
    private WebSocketNotifier $notifier;

    public function __construct(
        ?TransaksiDao $dao = null,
        ?WebSocketNotifier $notifier = null
    ) {
        $this->dao = $dao ?? new TransaksiDao();
        $this->notifier = $notifier ?? new WebSocketNotifier();
    }

    public function buatTransaksi(array $input): array {
        if (empty($input['no_transaksi']) && !empty($input['kode_transaksi'])) {
            $input['no_transaksi'] = $input['kode_transaksi'];
        }
        if (empty($input['no_transaksi'])) {
            $input['no_transaksi'] = 'TRX-' . date('YmdHis');
        }

        $input['id_user'] = $this->resolveUserId($input);
        $input['id_kategori_penyajian'] = $this->resolveKategoriPenyajianId($input);
        $input['id_metode_pembayaran'] = $this->resolveMetodePembayaranId($input);
        $input['items'] = $this->normalizeItems($input['items'] ?? []);

        $total = $this->resolveTotalTransaksi($input);
        if (!isset($input['total_transaksi'])) {
            $input['total_transaksi'] = $total;
        }
        if (!isset($input['total_bayar'])) {
            $input['total_bayar'] = $total;
        }
        if (empty($input['status'])) {
            $input['status'] = 'selesai';
        }

        $model = Transaksi::fromArray($input);
        $id = $this->dao->insert($model);
        if (property_exists($model, 'id') && empty($model->id)) {
            $model->id = $id;
        }

        $this->kirimNotif('transaksi_baru', [
            'id'           => $id,
            'no_transaksi' => $model->no_transaksi,
            'metode_bayar' => $model->metode_bayar ?? ($input['metode_pembayaran'] ?? ''),
            'total_bayar'  => $model->total_bayar ?? $total,
            'status'       => $model->status,
        ]);

        return $model->toArray();
    }

    /** @return array<int, array<string, mixed>> */
    public function daftarTransaksi(int $limit = 50): array {
        return $this->dao->getAll($limit);
    }

    public function ubahStatus(int $id, string $status): bool {
        $ok = $this->dao->updateStatus($id, $status);
        if ($ok) {
            $this->kirimNotif('transaksi_updated', [
                'id'     => $id,
                'status' => $status,
            ]);
        }
        return $ok;
    }

    private function normalizeItems($items): array {
        if (!is_array($items)) {
            return [];
        }

        $normalized = [];
        foreach ($items as $item) {
            if (!is_array($item)) {
                continue;
            }

            $idHidangan = null;
            foreach (['id_hidangan', 'hidangan_id', 'id_menu', 'menu_id', 'id'] as $key) {
                if (isset($item[$key]) && is_numeric($item[$key]) && (int) $item[$key] > 0) {
                    $idHidangan = (int) $item[$key];
                    break;
                }
            }

            if ($idHidangan === null) {
                $nama = trim((string) ($item['nama_hidangan'] ?? $item['nama_menu'] ?? $item['nama_item'] ?? $item['nama'] ?? ''));
                if ($nama !== '') {
                    $idHidangan = $this->lookupHidanganIdByName($nama);
                }
            }

            if ($idHidangan === null || $idHidangan <= 0) {
                throw new InvalidArgumentException(
                    'Item transaksi tidak memiliki id_hidangan yang valid: ' . json_encode($item, JSON_UNESCAPED_UNICODE)
                );
            }

            $qty = max(1, (int) ($item['qty'] ?? $item['jumlah'] ?? 1));
            $harga = (float) ($item['harga_jual'] ?? $item['harga_satuan'] ?? $item['harga'] ?? 0);
            $subtotal = isset($item['sub_total']) ? (float) $item['sub_total']
                : (isset($item['subtotal']) ? (float) $item['subtotal'] : ($qty * $harga));

            $item['id_hidangan'] = $idHidangan;
            $item['hidangan_id'] = $idHidangan;
            $item['qty'] = $qty;
            $item['harga_jual'] = $harga;
            $item['harga_satuan'] = $harga;
            $item['sub_total'] = $subtotal;
            $item['subtotal'] = $subtotal;

            $normalized[] = $item;
        }

        return $normalized;
    }

    private function lookupHidanganIdByName(string $nama): ?int {
        try {
            $pdo = $this->resolvePdo();
            if (!$pdo instanceof PDO) {
                return null;
            }
            $stmt = $pdo->prepare('SELECT id FROM hidangan WHERE LOWER(nama_hidangan) = LOWER(?) LIMIT 1');
            $stmt->execute([$nama]);
            $id = $stmt->fetchColumn();
            return ($id !== false && (int) $id > 0) ? (int) $id : null;
        } catch (Throwable $ignored) {
            return null;
        }
    }

    private function resolvePdo(): ?PDO {
        try {
            $ref = new ReflectionObject($this->dao);
            foreach (['pdo', 'db', 'conn'] as $prop) {
                if ($ref->hasProperty($prop)) {
                    $rp = $ref->getProperty($prop);
                    $rp->setAccessible(true);
                    $val = $rp->getValue($this->dao);
                    if ($val instanceof PDO) {
                        return $val;
                    }
                }
            }
        } catch (Throwable $ignored) {
        }

        if (class_exists('Database') && method_exists('Database', 'getConnection')) {
            $conn = Database::getConnection();
            if ($conn instanceof PDO) {
                return $conn;
            }
        }

        return null;
    }

    private function resolveUserId(array $input): int {
        foreach (['id_user', 'user_id'] as $key) {
            if (isset($input[$key]) && is_numeric($input[$key]) && (int) $input[$key] > 0) {
                return (int) $input[$key];
            }
        }

        if (session_status() === PHP_SESSION_NONE) {
            @session_start();
        }
        foreach (['id_user', 'user_id'] as $key) {
            if (!empty($_SESSION[$key]) && is_numeric($_SESSION[$key]) && (int) $_SESSION[$key] > 0) {
                return (int) $_SESSION[$key];
            }
        }
        if (!empty($_SESSION['user']['id_user']) && is_numeric($_SESSION['user']['id_user'])) {
            return (int) $_SESSION['user']['id_user'];
        }

        return 1;
    }

    private function resolveKategoriPenyajianId(array $input): int {
        foreach (['id_kategori_penyajian', 'kategori_penyajian_id'] as $key) {
            if (isset($input[$key]) && is_numeric($input[$key]) && (int) $input[$key] > 0) {
                return (int) $input[$key];
            }
        }

        $penyajian = strtolower(trim((string) ($input['penyajian'] ?? $input['jenis_penyajian'] ?? '')));
        $penyajian = preg_replace('/[\s_-]+/', ' ', $penyajian ?? '');

        $map = [
            'dine in'   => 1,
            'take away' => 2,
        ];

        return $map[$penyajian] ?? 1;
    }

    private function resolveMetodePembayaranId(array $input): int {
        foreach (['id_metode_pembayaran', 'metode_pembayaran_id', 'id_metode_bayar'] as $key) {
            if (isset($input[$key]) && is_numeric($input[$key]) && (int) $input[$key] > 0) {
                return (int) $input[$key];
            }
        }

        $metode = strtolower(trim((string) ($input['metode_pembayaran'] ?? $input['metode_bayar'] ?? '')));
        $metode = preg_replace('/[\s_-]+/', ' ', $metode ?? '');

        $map = [
            'tunai'       => 1,
            'cash'        => 1,
            'qris'        => 2,
            'kartu debit' => 3,
            'debit'       => 3,
        ];

        return $map[$metode] ?? 1;
    }

    private function resolveTotalTransaksi(array $input): float {
        foreach (['total_transaksi', 'total_bayar', 'total', 'subtotal'] as $key) {
            if (isset($input[$key]) && is_numeric($input[$key])) {
                return (float) $input[$key];
            }
        }
        return 0.0;
    }

    private function kirimNotif(string $event, array $data): void {
        try {
            $this->notifier->notify($event, $data, 'transaksi-service');
        } catch (Throwable $e) {
            error_log('[TransaksiService] Gagal notify ' . $event . ': ' . $e->getMessage());
        }
    }
}