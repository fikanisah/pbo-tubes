<?php
require_once __DIR__ . '/../core/Model.php';

class User extends Model {
    public function all(): array {
        return $this->db->query("
            SELECT u.id, u.id_role, r.nama_role, u.nama, u.username, u.created_at
            FROM user u
            LEFT JOIN role r ON u.id_role = r.id
            ORDER BY u.id DESC
        ")->fetchAll();
    }

    public function create(array $data): array {
        $stmt = $this->db->prepare("
            INSERT INTO user (id_role, nama, username, password_hash, created_at)
            VALUES (:id_role, :nama, :username, :password_hash, NOW())
        ");
        $stmt->execute([
            'id_role'       => $data['id_role'] ?? 2,
            'nama'          => $data['nama'] ?? '',
            'username'      => $data['username'] ?? '',
            'password_hash' => password_hash((string) ($data['password'] ?? '123456'), PASSWORD_BCRYPT),
        ]);

        $id = (int) $this->db->lastInsertId();
        $fetch = $this->db->prepare("SELECT id, id_role, nama, username, created_at FROM user WHERE id = :id");
        $fetch->execute(['id' => $id]);
        return $fetch->fetch() ?: [];
    }

    public function delete(int $id): bool {
        $stmt = $this->db->prepare("DELETE FROM user WHERE id = :id");
        return $stmt->execute(['id' => $id]) && $stmt->rowCount() > 0;
    }
}