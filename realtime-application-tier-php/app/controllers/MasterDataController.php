<?php

class MasterDataController extends Controller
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
        $resource = strtolower(trim($_GET['resource'] ?? 'hidangan'));

        if ($this->db !== null) {
            if ($resource === 'kategori') {
                $stmt = $this->db->query("SELECT id, nama_kategori, is_hidangan FROM kategori ORDER BY id DESC");
                $rows = $stmt->fetchAll(PDO::FETCH_ASSOC);
                $this->sendJson(200, 'success', 'Data kategori berhasil diambil', $rows);
                return;
            }

            $stmt = $this->db->query(
                "SELECT h.id, h.id_kategori, k.nama_kategori, h.nama_hidangan, h.deskripsi, h.harga_dasar, h.recommended, h.new_menu, h.active
                 FROM hidangan h
                 LEFT JOIN kategori k ON h.id_kategori = k.id
                 ORDER BY h.id DESC"
            );
            $rows = $stmt->fetchAll(PDO::FETCH_ASSOC);
            $this->sendJson(200, 'success', 'Data hidangan berhasil diambil', $rows);
            return;
        }

        $this->sendJson(500, 'error', 'Koneksi database tidak tersedia');
    }

    public function show($id): void
    {
        $resource = strtolower(trim($_GET['resource'] ?? 'hidangan'));
        $table = $resource === 'kategori' ? 'kategori' : 'hidangan';

        $stmt = $this->db->prepare("SELECT * FROM {$table} WHERE id = :id LIMIT 1");
        $stmt->execute([':id' => (int) $id]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!$row) {
            $this->sendJson(404, 'error', 'Data tidak ditemukan');
            return;
        }

        $this->sendJson(200, 'success', 'Detail data berhasil diambil', $row);
    }

    public function store(): void
    {
        $input = $this->getJsonInput();
        $resource = strtolower(trim($_GET['resource'] ?? 'hidangan'));

        if ($resource === 'kategori') {
            $namaKategori = trim((string) ($input['nama_kategori'] ?? $input['nama'] ?? ''));
            $isHidangan   = isset($input['is_hidangan']) ? (int) $input['is_hidangan'] : 1;

            if ($namaKategori === '') {
                $this->sendJson(400, 'error', 'nama_kategori wajib diisi');
                return;
            }

            $stmt = $this->db->prepare("INSERT INTO kategori (nama_kategori, is_hidangan) VALUES (:nama, :is_hidangan)");
            $stmt->execute([
                ':nama' => $namaKategori,
                ':is_hidangan' => $isHidangan,
            ]);

            $this->sendJson(201, 'success', 'Kategori berhasil ditambahkan', [
                'id' => (int) $this->db->lastInsertId(),
                'nama_kategori' => $namaKategori,
                'is_hidangan' => $isHidangan,
            ]);
            return;
        }

        $idKategori   = (int) ($input['id_kategori'] ?? 1);
        $namaHidangan = trim((string) ($input['nama_hidangan'] ?? $input['nama'] ?? ''));
        $deskripsi    = (string) ($input['deskripsi'] ?? '');
        $hargaDasar   = (float) ($input['harga_dasar'] ?? $input['harga'] ?? 0);
        $recommended  = isset($input['recommended']) ? (int) $input['recommended'] : 0;
        $newMenu      = isset($input['new_menu']) ? (int) $input['new_menu'] : 0;
        $active       = isset($input['active']) ? (int) $input['active'] : 1;

        if ($namaHidangan === '') {
            $this->sendJson(400, 'error', 'nama_hidangan wajib diisi');
            return;
        }

        $stmt = $this->db->prepare(
            "INSERT INTO hidangan (id_kategori, nama_hidangan, deskripsi, harga_dasar, recommended, new_menu, active)
             VALUES (:id_kategori, :nama_hidangan, :deskripsi, :harga_dasar, :recommended, :new_menu, :active)"
        );
        $stmt->execute([
            ':id_kategori'   => $idKategori,
            ':nama_hidangan' => $namaHidangan,
            ':deskripsi'     => $deskripsi,
            ':harga_dasar'   => $hargaDasar,
            ':recommended'   => $recommended,
            ':new_menu'      => $newMenu,
            ':active'        => $active,
        ]);

        $this->sendJson(201, 'success', 'Hidangan berhasil ditambahkan', [
            'id' => (int) $this->db->lastInsertId(),
            'id_kategori' => $idKategori,
            'nama_hidangan' => $namaHidangan,
            'harga_dasar' => $hargaDasar,
            'active' => $active,
        ]);
    }

    public function update($id): void
    {
        $input = $this->getJsonInput();
        $resource = strtolower(trim($_GET['resource'] ?? 'hidangan'));

        if ($resource === 'kategori') {
            $namaKategori = trim((string) ($input['nama_kategori'] ?? $input['nama'] ?? ''));
            $isHidangan   = isset($input['is_hidangan']) ? (int) $input['is_hidangan'] : 1;

            $stmt = $this->db->prepare("UPDATE kategori SET nama_kategori = :nama, is_hidangan = :is_hidangan WHERE id = :id");
            $stmt->execute([
                ':nama' => $namaKategori,
                ':is_hidangan' => $isHidangan,
                ':id' => (int) $id,
            ]);

            $this->sendJson(200, 'success', 'Kategori berhasil diperbarui', ['id' => (int) $id]);
            return;
        }

        $stmt = $this->db->prepare(
            "UPDATE hidangan
             SET id_kategori = :id_kategori,
                 nama_hidangan = :nama_hidangan,
                 deskripsi = :deskripsi,
                 harga_dasar = :harga_dasar,
                 recommended = :recommended,
                 new_menu = :new_menu,
                 active = :active
             WHERE id = :id"
        );
        $stmt->execute([
            ':id_kategori'   => (int) ($input['id_kategori'] ?? 1),
            ':nama_hidangan' => (string) ($input['nama_hidangan'] ?? $input['nama'] ?? ''),
            ':deskripsi'     => (string) ($input['deskripsi'] ?? ''),
            ':harga_dasar'   => (float) ($input['harga_dasar'] ?? $input['harga'] ?? 0),
            ':recommended'   => isset($input['recommended']) ? (int) $input['recommended'] : 0,
            ':new_menu'      => isset($input['new_menu']) ? (int) $input['new_menu'] : 0,
            ':active'        => isset($input['active']) ? (int) $input['active'] : 1,
            ':id'            => (int) $id,
        ]);

        $this->sendJson(200, 'success', 'Hidangan berhasil diperbarui', ['id' => (int) $id]);
    }

    public function destroy($id): void
    {
        $resource = strtolower(trim($_GET['resource'] ?? 'hidangan'));
        $table = $resource === 'kategori' ? 'kategori' : 'hidangan';

        $stmt = $this->db->prepare("DELETE FROM {$table} WHERE id = :id");
        $stmt->execute([':id' => (int) $id]);

        $this->sendJson(200, 'success', 'Data berhasil dihapus', ['id' => (int) $id]);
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