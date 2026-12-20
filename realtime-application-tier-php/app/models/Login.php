<?php

require_once __DIR__ . '/../config/Database.php';

class Login {

    private $db;

    public function __construct() {
        $this->db = Database::connect();
    }

    public function cekLogin($username, $password) {

        $sql = "SELECT id, id_user, role, username, password
                FROM login
                WHERE username = :username
                LIMIT 1";

        $stmt = $this->db->prepare($sql);

        $stmt->execute([
            ':username' => $username
        ]);

        $user = $stmt->fetch();

        if (!$user) {
            return false;
        }

        if (!password_verify($password, $user['password'])) {
            return false;
        }

        unset($user['password']);

        return $user;
    }
}
