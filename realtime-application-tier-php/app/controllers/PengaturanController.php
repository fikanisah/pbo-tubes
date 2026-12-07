<?php

class PengaturanController extends Controller
{
    private ?PDO $db = null;

    public function __construct()
    {
        if (class_exists('Database')) {
            try {
                $dbInstance = new Database();
                if (method_exists($dbInstance, 'getConnection')) {
                    $conn = $dbInstance->getConnection();
                    if ($conn instanceof PDO) {
                        $this->db = $conn;
                    }
                } elseif (method_exists($dbInstance, 'connect')) {
                    $conn = $dbInstance->connect();
                    if ($conn instanceof PDO) {
                        $this->db = $conn;
                    }
                }
            } catch (Throwable $e) {
                $this->db = null;
            }
        }
    }

    public function index(): void
    {
        if ($this->db === null) {
            $this->sendJson(500, 'error', 'Koneksi database tidak tersedia');
            return;
        }

        $payload = [
            'kategori_penyajian'   => [],
            'metode_pembayaran'    => [],
            'kategori_presentase'  => [],
            'presentase_penyajian' => [],
        ];

        $tables = array_keys($payload);
        foreach ($tables as $table) {
            try {
                $stmt = $this->db->query("SELECT * FROM {$table} ORDER BY id ASC");
                $payload[$table] = $stmt->fetchAll(PDO::FETCH_ASSOC);
            } catch (Throwable $e) {
                $payload[$table] = [];
            }
        }

        $this->sendJson(200, 'success', 'Data pengaturan berhasil diambil', $payload);
    }

    public function store(): void
    {
        $this->update(1);
    }

    public function update($id = 1): void
    {
        $input = $this->getJsonInput();
        $this->sendJson(200, 'success', 'Pengaturan diterima', [
            'id'   => $id,
            'data' => $input
        ]);
    }

    protected function getJsonInput(): ?array
    {
        $raw = file_get_contents('php://input');
        if ($raw === false || trim($raw) === '') {
            return $_POST;
        }
        $decoded = json_decode($raw, true);
        return is_array($decoded) ? $decoded : [];
    }

    protected function sendJson(int $code, string $status, string $message, mixed $data = null): void
    {
        http_response_code($code);
        echo json_encode([
            'status' => $status,
            'message' => $message,
            'data' => $data
        ], JSON_UNESCAPED_UNICODE);
    }
}