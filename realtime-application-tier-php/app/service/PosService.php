<?php

require_once __DIR__ . '/../dao/PosDao.php';
require_once __DIR__ . '/WsNotifier.php';

class PosService
{
    private PosDao $dao;
    private WsNotifier $notifier;

    public function __construct(PosDao $dao, ?WsNotifier $notifier = null)
    {
        $this->dao      = $dao;
        $this->notifier = $notifier ?? new WsNotifier();
    }

    public function getDashboardData(): array
    {
        $ringkasan = $this->dao->getRingkasanHariIni();
        $riwayat   = $this->dao->getRiwayatHariIni(50);

        return [
            'total_transaksi'  => $ringkasan['total_transaksi'],
            'total_pendapatan' => $ringkasan['total_pendapatan'],
            'total_stok'       => $ringkasan['total_stok'],
            'riwayat'          => $riwayat,
        ];
    }

    public function listMenu(?string $keyword = null): array
    {
        return $this->dao->getAllHidangan($keyword);
    }

    public function simpanTransaksi(array $payload): array
    {
        $penyajian = trim((string) ($payload['penyajian'] ?? 'Dine In'));
        $metode    = trim((string) ($payload['metode_pembayaran'] ?? 'Tunai'));
        $bayar     = (float) ($payload['bayar'] ?? 0);
        $itemsIn   = $payload['items'] ?? [];

        if (!is_array($itemsIn) || count($itemsIn) === 0) {
            throw new InvalidArgumentException('Keranjang tidak boleh kosong.');
        }

        $subtotal = 0.0;
        $itemsOut = [];

        foreach ($itemsIn as $raw) {
            $hidanganId = (int) ($raw['hidangan_id'] ?? 0);
            $qty        = (int) ($raw['qty'] ?? 0);
            if ($hidanganId <= 0 || $qty <= 0) {
                throw new InvalidArgumentException('Item transaksi tidak valid.');
            }

            $menu = $this->dao->getHidanganById($hidanganId);
            if (!$menu) {
                throw new RuntimeException("Menu ID {$hidanganId} tidak ditemukan.");
            }

            $pakaiPromo = !empty($menu['aktif_promo']) && (float) $menu['harga_promo'] > 0;
            $harga      = $pakaiPromo ? (float) $menu['harga_promo'] : (float) $menu['harga'];
            $lineSub    = round($harga * $qty, 2);

            $subtotal += $lineSub;
            $itemsOut[] = [
                'hidangan_id'  => $hidanganId,
                'nama_item'    => $menu['nama_hidangan'],
                'qty'          => $qty,
                'harga_satuan' => $harga,
                'subtotal'     => $lineSub,
            ];
        }

        // Biaya layanan 5% khusus Dine In, pajak restoran 10%
        $biayaLayanan = (strcasecmp($penyajian, 'Dine In') === 0)
            ? round($subtotal * 0.05, 2)
            : 0.0;
        $pajak        = round(($subtotal + $biayaLayanan) * 0.10, 2);
        $total        = round($subtotal + $biayaLayanan + $pajak, 2);

        if ($bayar < $total) {
            throw new InvalidArgumentException('Uang bayar kurang dari total transaksi.');
        }

        $kembalian = round($bayar - $total, 2);
        $kodeJenis = (strcasecmp($penyajian, 'Dine In') === 0) ? 'DI' : 'TA';
        $noTrans   = sprintf('TR-%s-%s-%03d', $kodeJenis, date('Ymd'), random_int(1, 999));

        $header = [
            'no_transaksi'      => $noTrans,
            'penyajian'         => $penyajian,
            'metode_pembayaran' => $metode,
            'subtotal'          => $subtotal,
            'biaya_layanan'     => $biayaLayanan,
            'pajak'             => $pajak,
            'total'             => $total,
            'bayar'             => $bayar,
            'kembalian'         => $kembalian,
        ];

        $id        = $this->dao->insertTransaksi($header, $itemsOut);
        $totalStok = $this->dao->hitungTotalStok();
        $result    = array_merge(
            ['id' => $id, 'total_stok' => $totalStok],
            $header,
            ['items' => $itemsOut]
        );

        // Broadcast event WebSocket non-blocking
        $this->notifier->tryBroadcast('transaction.created', [
            'id'           => $id,
            'no_transaksi' => $noTrans,
            'penyajian'    => $penyajian,
            'metode'       => $metode,
            'total'        => $total,
            'bayar'        => $bayar,
            'kembalian'    => $kembalian,
            'total_stok'   => $totalStok,
        ]);

        return $result;
    }
}