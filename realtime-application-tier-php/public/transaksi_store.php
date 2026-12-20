<?php
// public/api/transaksi_store.php
require_once __DIR__ . '/../../config/database.php'; // menyediakan $pdo (PDO)
require_once __DIR__ . '/../../app/dao/PosDAO.php';
require_once __DIR__ . '/../../app/service/PosService.php';
require_once __DIR__ . '/../../app/controllers/PosController.php';

$body = json_decode(file_get_contents('php://input') ?: '[]', true);
$controller = new PosController(new PosService(new PosDAO($pdo), new WebSocketNotifier('http://localhost:3000/notify')));
$controller->storeTransaksi(is_array($body) ? $body : []);