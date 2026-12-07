<?php

class DashboardController extends Controller
{
    private ?PDO $db = null;

    public function __construct()
    {
        if (class_exists('Database')) {
            try {
                $dbInstance = new Database();
                if (method_exists($dbInstance, 'getConnection')) {
                    $conn =$dbInstance->getConnection();
                    if ($conn instanceof PDO) {
                        $this->db =$conn;
                    }
                } elseif (method_exists($dbInstance, 'connect')) {
                    $conn =$dbInstance->connect();
                    if ($conn instanceof PDO) {
                        $this->db =$conn;
                    }
                }
            } catch (Throwable $e) {$this->db = null;
            }
        }
    }

    public function index(): void
    {
        if ($this->db === null) {$this->sendJson(500, 'error', 'Koneksi database tidak tersedia');
            return;
        }

        $summary = [
            'total_pendapatan_hari_ini' => 0.0,
            'total_transaksi_hari_ini' => 0,
            'total_hidangan_aktif' => 0,
            'total_hidangan' => 0,
        ];

        $stmtTrx =$this->db->query(
            "SELECT COUNT(*) AS jml, COALESCE(SUM(total_bayar), 0) AS omzet
             FROM transaksi
             WHERE tanggal = CURDATE()"
        );
        if ($stmtTrx && ($row =$stmtTrx->fetch(PDO::FETCH_ASSOC))) {
            $summary['total_transaksi_hari_ini'] = (int) ($row['jml'] ?? 0);
            $summary['total_pendapatan_hari_ini'] = (float) ($row['omzet'] ?? 0);
        }

        $stmtMenu =$this->db->query(
            "SELECT COUNT(*) AS total,
                    COALESCE(SUM(CASE WHEN active = 1 THEN 1 ELSE 0 END), 0) AS aktif
             FROM hidangan"
        );
        if ($stmtMenu && ($row =$stmtMenu->fetch(PDO::FETCH_ASSOC))) {
            $summary['total_hidangan'] = (int) ($row['total'] ?? 0);
            $summary['total_hidangan_aktif'] = (int) ($row['aktif'] ?? 0);
        }

        $this->sendJson(200, 'success', 'Ringkasan dashboard berhasil diambil',$summary);
    }

    protected function sendJson(int $code, string$status, string $message, mixed$data = null): void
    {
        http_response_code($code);
        echo json_encode([
            'status' => $status,
            'message' => $message,
            'data' => $data
        ], JSON_UNESCAPED_UNICODE);
    }
}