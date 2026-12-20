<?php

class Transaksi {
    public ?int $id;
    public string $noTransaksi;
    public string $waktu;
    public string $penyajian;
    public string $metodeBayar;
    public int $subtotal;
    public int $biayaLayanan;
    public int $pajakRestoran;
    public int $totalHarga;
    public int $uangBayar;
    public int $kembalian;
    public array $items;

    public function __construct(
        string $noTransaksi,
        string $waktu,
        string $penyajian,
        string $metodeBayar,
        int $subtotal,
        int $biayaLayanan,
        int $pajakRestoran,
        int $totalHarga,
        int $uangBayar,
        int $kembalian,
        array $items = [],
        ?int $id = null
    ) {
        $this->id = $id;
        $this->noTransaksi = $noTransaksi;
        $this->waktu = $waktu;
        $this->penyajian = $penyajian;
        $this->metodeBayar = $metodeBayar;
        $this->subtotal = $subtotal;
        $this->biayaLayanan = $biayaLayanan;
        $this->pajakRestoran = $pajakRestoran;
        $this->totalHarga = $totalHarga;
        $this->uangBayar = $uangBayar;
        $this->kembalian = $kembalian;
        $this->items = $items;
    }
}