
<?php

require_once __DIR__ . '/app/config/Database.php';

$db = Database::connect();

$stmt = $db->query("SELECT id, password FROM login");
$users = $stmt->fetchAll();

foreach ($users as $user) {
    $info = password_get_info($user['password']);

    if ($info['algoName'] === 'unknown') {
        $hash = password_hash($user['password'], PASSWORD_DEFAULT);

        $update = $db->prepare(
            "UPDATE login SET password = :password WHERE id = :id"
        );

        $update->execute([
            ':password' => $hash,
            ':id' => $user['id']
        ]);
    }
}

echo "Password berhasil diperbarui.";
