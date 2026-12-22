<?php

class Transaksi
{
    public $id;
    public $no_transaksi;
    public $id_user;
    public $id_kategori_penyajian;
    public $id_metode_pembayaran;
    public $total_transaksi;
    public $total_biaya_layanan;
    public $total_pajak_restoran;
    public $total_bayar;
    public $uang_kembali;
    public $tanggal;
    public $waktu;
    public $status;
    public $items = [];

    public function __construct()
    {
        $this->total_transaksi = 0;
        $this->total_biaya_layanan = 0;
        $this->total_pajak_restoran = 0;
        $this->total_bayar = 0;
        $this->uang_kembali = 0;
        $this->status = 'selesai';
    }

    public static function fromArray(array $data): self
    {
        $trx = new self();

        $trx->id = $data['id'] ?? null;
        $trx->no_transaksi = $data['no_transaksi'] ?? '';
        $trx->id_user = $data['id_user'] ?? null;

        $trx->id_kategori_penyajian =
            $data['id_kategori_penyajian'] ?? null;

        $trx->id_metode_pembayaran =
            $data['id_metode_pembayaran'] ?? null;

        $trx->total_transaksi =
            $data['total_transaksi'] ?? 0;

        $trx->total_biaya_layanan =
            $data['total_biaya_layanan'] ?? 0;

        $trx->total_pajak_restoran =
            $data['total_pajak_restoran'] ?? 0;

        $trx->total_bayar = $data['total_bayar'] ?? 0;
        $trx->uang_kembali = $data['uang_kembali'] ?? 0;

        $trx->tanggal = $data['tanggal'] ?? date('Y-m-d');
        $trx->waktu = $data['waktu'] ?? date('H:i:s');
        $trx->status = $data['status'] ?? 'selesai';

        $trx->items = $data['items'] ?? [];

        return $trx;
    }

    public function toArray(): array
    {
        return [
            'id'                     => $this->id,
            'no_transaksi'           => $this->no_transaksi,
            'id_user'                => $this->id_user,
            'id_kategori_penyajian'  => $this->id_kategori_penyajian,
            'id_metode_pembayaran'   => $this->id_metode_pembayaran,
            'total_transaksi'        => $this->total_transaksi,
            'total_biaya_layanan'    => $this->total_biaya_layanan,
            'total_pajak_restoran'   => $this->total_pajak_restoran,
            'total_bayar'            => $this->total_bayar,
            'uang_kembali'           => $this->uang_kembali,
            'tanggal'                => $this->tanggal,
            'waktu'                  => $this->waktu,
            'status'                 => $this->status,
            'items'                  => $this->items,
        ];
    }
}