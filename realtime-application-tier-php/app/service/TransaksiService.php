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
        if (empty($input['no_transaksi'])) {
            $input['no_transaksi'] = 'TRX-' . date('YmdHis');
        }

        $model = Transaksi::fromArray($input);
        $id = $this->dao->insert($model);

        $this->kirimNotif('transaksi_baru', [
            'id'           => $id,
            'no_transaksi' => $model->no_transaksi,
            'metode_bayar' => $model->metode_bayar,
            'total_bayar'  => $model->total_bayar,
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

    private function kirimNotif(string $event, array $data): void {
        try {
            $this->notifier->notify($event, $data, 'transaksi-service');
        } catch (Throwable $e) {
            error_log('[TransaksiService] Gagal notify ' . $event . ': ' . $e->getMessage());
        }
    }
}