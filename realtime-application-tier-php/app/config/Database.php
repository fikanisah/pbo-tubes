<?php

require_once __DIR__ . '/Config.php';

class Database {

    private static ?PDO $instance = null;

    public static function getConnection(): PDO {

        if (self::$instance === null) {

            $dsn = sprintf(
                "mysql:host=%s;port=%s;dbname=%s;charset=%s",
                Config::$DB_HOST,
                Config::$DB_PORT,
                Config::$DB_NAME,
                Config::$DB_CHARSET
            );

            self::$instance = new PDO(
                $dsn,
                Config::$DB_USER,
                Config::$DB_PASS,
                [
                    PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
                    PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
                    PDO::ATTR_EMULATE_PREPARES => false
                ]
            );
        }

        return self::$instance;
    }

    public static function connect(): PDO {
        return self::getConnection();
    }
}
