<?php

require_once __DIR__ . '/../models/Login.php';

class LoginController {

    private Login $loginModel;

    public function __construct() {
        $this->loginModel = new Login();
    }

    public function login(array $data): array {
        $username = trim((string) ($data['username'] ?? ''));
        $password = (string) ($data['password'] ?? '');

        if ($username === '' || $password === '') {
            return [
                'status' => 'error',
                'message' => 'Username dan password wajib diisi.'
            ];
        }

        $user = $this->loginModel->cekLogin($username, $password);

        if (!$user) {
            return [
                'status' => 'error',
                'message' => 'Username atau password salah.'
            ];
        }

        return [
            'status' => 'success',
            'message' => 'Login berhasil.',
            'data' => $user
        ];
    }
}