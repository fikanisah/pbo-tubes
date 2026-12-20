<?php

require_once __DIR__ . '/../models/Login.php';

class LoginController {

    private $loginModel;

    public function __construct() {
        $this->loginModel = new Login();
    }

    public function login($data) {

        $username = trim($data['username'] ?? '');
        $password = $data['password'] ?? '';

        if ($username === '' || $password === '') {
            return [
                'status' => 'error',
                'message' => 'Username dan password wajib diisi.'
            ];
        }

        $user = $this->loginModel->cekLogin(
            $username,
            $password
        );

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
