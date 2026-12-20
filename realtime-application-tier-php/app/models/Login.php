<?php

require_once __DIR__ . '/../config/Database.php';

class Login
{
    private PDO $pdo;

    public function __construct()
    {
        $this->pdo = Database::getConnection();
    }

    public function cekLogin(string $username, string $password): ?array
    {
        $stmt = $this->pdo->prepare(
            'SELECT l.id, l.id_user, l.role, l.username, l.password, u.nama
             FROM login l
             LEFT JOIN user u ON u.id = l.id_user
             WHERE l.username = :username
             LIMIT 1'
        );
        $stmt->execute(['username' => $username]);
        $row = $stmt->fetch(PDO::FETCH_ASSOC);

        if (!$row) {
            return null;
        }

        $storedPassword = (string) ($row['password'] ?? '');
        $info = pathinfo($storedPassword);
        $isHashed = str_starts_with($storedPassword, '$2y$')
            || str_starts_with($storedPassword, '$2a$')
            || str_starts_with($storedPassword, '$argon2');

        $valid = $isHashed
            ? password_verify($password, $storedPassword)
            : hash_equals($storedPassword, $password);

        if (!$valid) {
            return null;
        }

        return [
            'id'       => (int) $row['id'],
            'id_user'  => (int) $row['id_user'],
            'username' => (string) $row['username'],
            'role'     => (string) $row['role'],
            'nama'     => $row['nama'] ?? (string) $row['username'],
        ];
    }
}