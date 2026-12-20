<?php

require_once __DIR__ . '/../dao/PosDAO.php';
require_once __DIR__ . '/WebSocketNotifier.php';

class PosService {
    private PosDAO $dao;
    private WebSocketNotifier $notifier;

    public function __construct(PosDAO $dao, ?WebSocketNotifier $notifier = null) {
        $this->dao = $dao;
        $this->notifier = $notifier ?? new WebSocketNotifier();
    }

    public function getMenus(): array {
        return $this->dao->getAllMenus();
    }

    public function getDashboardPayload(): array {
        return [
            'connected' => true,
            'summary'   => $this->dao->getDashboardSummary(),
            'riwayat'   => $this->dao->getTodayTransactions(30),
        ];
    }

    public function getStruk(int $id): ?array {
        return $this->dao->getTransactionDetail($id);
    }

    public function simpanTransaksi(array $input): array {
        $items = $input['items'] ?? [];
        if (!is_array($items) || count($items) === 0) {
            throw new InvalidArgumentException('Keranjang transaksi masih kosong.');
        }

        $penyajian = (($input['penyajian'] ?? 'Dine In') === 'Take Away') ? 'Take Away' : 'Dine In';
        $metode = trim((string)($input['metode_bayar'] ?? 'Tunai'));
        if ($metode === '') {
            $metode = 'Tunai';
        }

        $subtotal = 0;
        $normalizedItems = [];
        foreach ($items as $item) {
            $qty = (int)($item['qty'] ?? 0);
            $harga = (int)($item['harga_satuan'] ?? 0);
            if ($qty <= 0 || $harga < 0) {
                continue;
            }
            $subItem = $harga * $qty;
            $subtotal += $subItem;
            $normalizedItems[] = [
                'nama_menu'     => (string)($item['nama_menu'] ?? 'Menu'),
                'harga_satuan'  => $harga,
                'qty'           => $qty,
                'subtotal_item' => $subItem,
            ];
        }

        if (count($normalizedItems) === 0) {
            throw new InvalidArgumentException('Item transaksi tidak valid.');
        }

        $biayaLayanan = ($penyajian === 'Dine In') ? (int)round($subtotal * 0.05) : 0;
        $pajakRestoran = (int)round(($subtotal + $biayaLayanan) * 0.10);
        $totalHarga = $subtotal + $biayaLayanan + $pajakRestoran;

        $uangBayar = (int)($input['uang_bayar'] ?? 0);
        if ($uangBayar < $totalHarga) {
            throw new InvalidArgumentException('Uang bayar kurang dari total transaksi.');
        }

        $kembalian = $uangBayar - $totalHarga;
        $kodeBagian = ($penyajian === 'Dine In') ? 'DI' : 'TA';
        $noTransaksi = 'TR-' . $kodeBagian . '-' . date('Ymd') . '-' . str_pad((string)rand(1, 999), 3, '0', STR_PAD_LEFT);
        $waktu = date('H:i');

        $trx = new Transaksi(
            $noTransaksi,
            $waktu,
            $penyajian,
            $metode,
            $subtotal,
            $biayaLayanan,
            $pajakRestoran,
            $totalHarga,
            $uangBayar,
            $kembalian,
            $normalizedItems
        );

        $id = $this->dao->insertTransaction($trx);
        $trx->id = $id;

        $payload = [
            'id'             => $trx->id,
            'no_transaksi'   => $trx->noTransaksi,
            'waktu'          => $trx->waktu,
            'penyajian'      => $trx->penyajian,
            'metode_bayar'   => $trx->metodeBayar,
            'subtotal'       => $trx->subtotal,
            'biaya_layanan'  => $trx->biayaLayanan,
            'pajak_restoran' => $trx->pajakRestoran,
            'total_harga'    => $trx->totalHarga,
            'uang_bayar'     => $trx->uangBayar,
            'kembalian'      => $trx->kembalian,
            'items'          => $trx->items,
            'summary'        => $this->dao->getDashboardSummary(),
        ];

        try {
            $this->notifier->notify('transaksi_baru', $payload);
        } catch (Throwable $e) {
            error_log('[WebSocket Notify Error] ' . $e->getMessage());
        }

        return $payload;
    }
}