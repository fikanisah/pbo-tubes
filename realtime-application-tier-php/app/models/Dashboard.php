<?php
require_once __DIR__ . '/../core/Model.php';

class Dashboard extends Model {
    public function summary(): array {
        $totalTransaksi = (int) $this->db
            ->query("SELECT COUNT(*) FROM transaksi")
            ->fetchColumn();

        $totalPendapatan = (float) $this->db
            ->query("SELECT COALESCE(SUM(total_bayar), 0) FROM transaksi")
            ->fetchColumn();

        $totalHidangan = (int) $this->db
            ->query("SELECT COUNT(*) FROM hidangan")
            ->fetchColumn();

        $totalUser = (int) $this->db
            ->query("SELECT COUNT(*) FROM user")
            ->fetchColumn();

        return [
            'total_transaksi' => $totalTransaksi,
            'total_pendapatan' => $totalPendapatan,
            'total_hidangan' => $totalHidangan,
            'total_user' => $totalUser,
        ];
    }
}