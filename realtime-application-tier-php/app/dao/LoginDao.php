<?php

require_once __DIR__ . '/../config/Database.php';

class LoginDao
{
    private PDO $pdo;

    public function __construct(?PDO $pdo = null)
    {
        $this->pdo = $pdo ?? Database::getConnection();
    }

    public function findByUsername(string $username): ?array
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

        return $row ?: null;
    }
}