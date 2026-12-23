<?php

require_once __DIR__ . '/../dao/LoginDao.php';

class LoginService
{
    private LoginDao $loginDao;

    public function __construct(?LoginDao $loginDao = null)
    {
        $this->loginDao = $loginDao ?? new LoginDao();
    }

    public function autentikasi(string $username, string $password): ?array
    {
        $row = $this->loginDao->findByUsername($username);

        if (!$row) {
            return null;
        }

        $storedPassword = (string) ($row['password'] ?? '');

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