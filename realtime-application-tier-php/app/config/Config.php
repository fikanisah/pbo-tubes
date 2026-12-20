<?php

class Config
{
    public static string $DB_HOST = '127.0.0.1';
    public static string $DB_PORT = '3306';
    public static string $DB_NAME = 'oxygen_coffee_db';
    public static string $DB_CHARSET = 'utf8mb4';
    public static string $DB_USER = 'root';
    public static string $DB_PASS = '';

    public static string $WS_BROADCAST_URL = 'http://127.0.0.1:3001/broadcast';
    public static float $WS_TIMEOUT = 3.0;
}
