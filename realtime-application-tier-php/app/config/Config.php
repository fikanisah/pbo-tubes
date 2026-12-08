<?php
class Config {
    public static $DB_HOST = "localhost";
    public static $DB_PORT = "3306";
    public static $DB_NAME = "oxygen_coffee_db";
    public static $DB_USER = "root";
    public static $DB_PASS = "";
    public static $DB_CHARSET = "utf8mb4";

    public static $APP_NAME = "REST API PHP - Oksigen Coffee";
    public static $DEBUG_MODE = true; // ubah ke false jika sudah tahap produksi/final

    public static $WS_BROADCAST_URL = "http://127.0.0.1:3001/broadcast";
    public static $WS_CLIENT_URL = "ws://127.0.0.1:3001";
    public static $WS_TIMEOUT = 3;
}