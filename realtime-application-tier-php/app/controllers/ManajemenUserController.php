<?php

class ManajemenUserController extends Controller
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

        try {
            $stmt = $this->db->query(
                "SELECT u.id, u.id_role, r.nama_role, u.username, u.nama
                 FROM `user` u
                 LEFT JOIN `role` r ON u.id_role = r.id
                 ORDER BY u.id DESC"
            );
        } catch (Throwable $e) {
            $stmt = $this->db->query("SELECT id, id_role, username, nama FROM `user` ORDER BY id DESC");
        }

        $rows = $stmt->fetchAll(PDO::FETCH_ASSOC);
        $this->sendJson(200, 'success', 'Data user berhasil diambil', $rows);
    }

    public function show($id): void
    {
        if ($this->db === null) {
            $this->sendJson(500, 'error', 'Koneksi database tidak tersedia');
            return;
        }

        $stmt = $this->db->prepare("SELECT id, id_role, username, nama FROM `user` WHERE id = :id LIMIT 1");
        $stmt->execute([':id' => (int) $id]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!$row) {
            $this->sendJson(404, 'error', 'User tidak ditemukan');
            return;
        }

        $this->sendJson(200, 'success', 'Detail user berhasil diambil', $row);
    }

    public function store(): void
    {
        if ($this->db === null) {
            $this->sendJson(500, 'error', 'Koneksi database tidak tersedia');
            return;
        }

        $input = $this->getJsonInput();
        $idRole   = (int) ($input['id_role'] ?? 1);
        $username = trim((string) ($input['username'] ?? ''));
        $password = (string) ($input['password'] ?? '');
        $nama     = trim((string) ($input['nama'] ?? ''));

        if ($username === '' || $password === '' || $nama === '') {
            $this->sendJson(400, 'error', 'id_role, username, password, dan nama wajib diisi');
            return;
        }

        $hashedPassword = password_hash($password, PASSWORD_BCRYPT);

        $stmt = $this->db->prepare(
            "INSERT INTO `user` (id_role, username, password, nama)
             VALUES (:id_role, :username, :password, :nama)"
        );
        $stmt->execute([
            ':id_role'  => $idRole,
            ':username' => $username,
            ':password' => $hashedPassword,
            ':nama'     => $nama,
        ]);

        $this->sendJson(201, 'success', 'User berhasil ditambahkan', [
            'id'       => (int) $this->db->lastInsertId(),
            'id_role'  => $idRole,
            'username' => $username,
            'nama'     => $nama,
        ]);
    }

    public function update($id): void
    {
        if ($this->db === null) {
            $this->sendJson(500, 'error', 'Koneksi database tidak tersedia');
            return;
        }

        $input = $this->getJsonInput();
        $idRole   = (int) ($input['id_role'] ?? 1);
        $username = trim((string) ($input['username'] ?? ''));
        $nama     = trim((string) ($input['nama'] ?? ''));
        $password = (string) ($input['password'] ?? '');

        if ($password !== '') {
            $stmt = $this->db->prepare(
                "UPDATE `user`
                 SET id_role = :id_role, username = :username, password = :password, nama = :nama
                 WHERE id = :id"
            );
            $stmt->execute([
                ':id_role'  => $idRole,
                ':username' => $username,
                ':password' => password_hash($password, PASSWORD_BCRYPT),
                ':nama'     => $nama,
                ':id'       => (int) $id,
            ]);
        } else {
            $stmt = $this->db->prepare(
                "UPDATE `user`
                 SET id_role = :id_role, username = :username, nama = :nama
                 WHERE id = :id"
            );
            $stmt->execute([
                ':id_role'  => $idRole,
                ':username' => $username,
                ':nama'     => $nama,
                ':id'       => (int) $id,
            ]);
        }

        $this->sendJson(200, 'success', 'User berhasil diperbarui', [
            'id'       => (int) $id,
            'id_role'  => $idRole,
            'username' => $username,
            'nama'     => $nama,
        ]);
    }

    public function destroy($id): void
    {
        if ($this->db === null) {
            $this->sendJson(500, 'error', 'Koneksi database tidak tersedia');
            return;
        }

        $stmt = $this->db->prepare("DELETE FROM `user` WHERE id = :id");
        $stmt->execute([':id' => (int) $id]);

        $this->sendJson(200, 'success', 'User berhasil dihapus', ['id' => (int) $id]);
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