<?php
require_once __DIR__ . '/../controllers/ApiController.php';

class App {
    public function run(): void {
        if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
            header('Access-Control-Allow-Origin: *');
            header('Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS');
            header('Access-Control-Allow-Headers: Content-Type, Authorization');
            http_response_code(204);
            exit;
        }

        $uriPath = parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH) ?: '/';
        $route = trim($_GET['route'] ?? '', '/');

        if ($route === '') {
            $scriptDir = dirname($_SERVER['SCRIPT_NAME']);
            $cleanUri = preg_replace('#^' . preg_quote($scriptDir, '#') . '#', '', $uriPath);
            $route = trim($cleanUri, '/');
            $route = preg_replace('#^(index\.php/|api/)#', '', $route);
        }

        $controller = new ApiController();
        $controller->handle($route, $_SERVER['REQUEST_METHOD']);
    }
}