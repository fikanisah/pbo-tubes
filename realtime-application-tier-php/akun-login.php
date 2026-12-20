<?php

require_once __DIR__ . '/app/config/Database.php';

if (PHP_SAPI !== 'cli') {
    die("File ini hanya dijalankan melalui terminal.");
}

$id_user = $argv[1] ?? null;
$role = $argv[2] ?? null;
$username = $argv[3] ?? null;
$password = $argv[4] ?? null;

if (!$id_user || !$role || !$username || !$password) {
    die("Format: php buat_akun_login.php id_user role username password");
}

try {
    $db = Database::connect();

    $passwordHash = password_hash($password, PASSWORD_DEFAULT);

    $sql = "INSERT INTO login (id_user, role, username, password)
            VALUES (:id_user, :role, :username, :password)";

    $stmt = $db->prepare($sql);

    $stmt->execute([
        ':id_user' => $id_user,
        ':role' => $role,
        ':username' => $username,
        ':password' => $passwordHash
    ]);

    echo "Akun berhasil dibuat.";

} catch (PDOException $e) {
    echo "Gagal membuat akun: " . $e->getMessage();
}