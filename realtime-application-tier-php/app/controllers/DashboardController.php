<?php

require_once __DIR__ . '/../core/Controller.php';
require_once __DIR__ . '/../config/Database.php';

class DashboardController extends Controller
{
    private ?PDO $db = null;

    public function __construct()
    {
        try {
            $conn = Database::getConnection();
            if ($conn instanceof PDO) {
                $this->db = $conn;
            }
        } catch (Throwable $e) {
            $this->db = null;
            $this->lastDbError = $e->getMessage();
        }
    }

    private string $lastDbError = 'Koneksi database tidak tersedia';

    public function index(): void
    {
        if ($this->db === null) {
            $this->sendJson(500, 'error', $this->lastDbError);
            return;
        }

        $summary = [
            'total_pendapatan_hari_ini' => 0.0,
            'total_transaksi_hari_ini'  => 0,
            'total_hidangan_aktif'      => 0,
            'total_hidangan'            => 0,
        ];

        try {
            $stmtTrx = $this->db->query(
                "SELECT COUNT(*) AS jml, COALESCE(SUM(total_bayar), 0) AS omzet
                 FROM transaksi
                 WHERE DATE(tanggal) = CURDATE()"
            );
            if ($stmtTrx && ($row = $stmtTrx->fetch(PDO::FETCH_ASSOC))) {
                $summary['total_transaksi_hari_ini']  = (int) ($row['jml'] ?? 0);
                $summary['total_pendapatan_hari_ini'] = (float) ($row['omzet'] ?? 0);
            }

            $stmtMenu = $this->db->query(
                "SELECT COUNT(*) AS total,
                        COALESCE(SUM(CASE WHEN active = 1 THEN 1 ELSE 0 END), 0) AS aktif
                 FROM hidangan"
            );
            if ($stmtMenu && ($row = $stmtMenu->fetch(PDO::FETCH_ASSOC))) {
                $summary['total_hidangan']       = (int) ($row['total'] ?? 0);
                $summary['total_hidangan_aktif'] = (int) ($row['aktif'] ?? 0);
            }

            $this->sendJson(200, 'success', 'Ringkasan dashboard berhasil diambil', $summary);
        } catch (Throwable $e) {
            $this->sendJson(500, 'error', 'Gagal mengambil ringkasan dashboard: ' . $e->getMessage());
        }
    }

    protected function sendJson(int $code, string $status, string $message, mixed $data = null): void
    {
        if (ob_get_level() > 0) {
            ob_clean();
        }

        http_response_code($code);
        header('Content-Type: application/json; charset=utf-8');
        header('Access-Control-Allow-Origin: *');
        header('Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS');
        header('Access-Control-Allow-Headers: Content-Type, Authorization');

        echo json_encode([
            'status'  => $status,
            'message' => $message,
            'data'    => $data,
        ], JSON_UNESCAPED_UNICODE);
        exit;
    }
}

$scriptName = basename($_SERVER['SCRIPT_FILENAME'] ?? '');
if ($scriptName === 'index.php' && isset($_GET['route']) && $_GET['route'] === 'dashboard') {
    $controller = new DashboardController();
    $controller->index();
}
