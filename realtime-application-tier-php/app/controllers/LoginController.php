<?php

require_once __DIR__ . '/../service/LoginService.php';

class LoginController
{
    private LoginService $loginService;

    public function __construct(?LoginService $loginService = null)
    {
        $this->loginService = $loginService ?? new LoginService();
    }

    public function login(array $data): array
    {
        $username = trim((string) ($data['username'] ?? ''));
        $password = (string) ($data['password'] ?? '');

        if ($username === '' || $password === '') {
            return [
                'status' => 'error',
                'message' => 'Username dan password wajib diisi.'
            ];
        }

        $user = $this->loginService->autentikasi($username, $password);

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