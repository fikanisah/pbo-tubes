<?php

class Transaksi {
    public ?int $id = null;
    public string $no_transaksi = '';
    public string $metode_bayar = 'tunai';
    public float $total_bayar = 0.0;
    public string $status = 'selesai';
    public ?string $created_at = null;
    /** @var array<int, array<string, mixed>> */
    public array $items = [];

    public static function fromArray(array $row): self {
        $t = new self();
        $t->id = isset($row['id']) ? (int)$row['id'] : null;
        $t->no_transaksi = (string)($row['no_transaksi'] ?? '');
        $t->metode_bayar = (string)($row['metode_bayar'] ?? 'tunai');
        $t->total_bayar = (float)($row['total_bayar'] ?? 0);
        $t->status = (string)($row['status'] ?? 'selesai');
        $t->created_at = isset($row['created_at']) ? (string)$row['created_at'] : null;
        if (isset($row['items']) && is_array($row['items'])) {
            $t->items = $row['items'];
        }
        return $t;
    }

    public function toArray(): array {
        return [
            'id'           => $this->id,
            'no_transaksi' => $this->no_transaksi,
            'metode_bayar' => $this->metode_bayar,
            'total_bayar'  => $this->total_bayar,
            'status'       => $this->status,
            'created_at'   => $this->created_at,
            'items'        => $this->items,
        ];
    }
}