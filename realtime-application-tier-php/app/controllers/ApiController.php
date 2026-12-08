<?php
require_once __DIR__ . '/../core/Controller.php';
require_once __DIR__ . '/../models/Hidangan.php';
require_once __DIR__ . '/../models/Kategori.php';
require_once __DIR__ . '/../models/Transaksi.php';
require_once __DIR__ . '/../models/User.php';
require_once __DIR__ . '/../models/Dashboard.php';

class ApiController extends Controller {
    public function handle(string $route, string $method): void {
        $segments = array_values(array_filter(explode('/', $route)));
        $resource = $segments[0] ?? '';
        $id = isset($segments[1]) && is_numeric($segments[1]) ? (int) $segments[1] : null;
        $input = $this->getJsonInput();

        try {
            switch ($resource) {
                case 'dashboard':
                case 'report':
                    $dash = new Dashboard();
                    $trx = new Transaksi();
                    $this->json([
                        'status'  => 'ok',
                        'summary' => $dash->summary(),
                        'recent'  => $trx->recent(20),
                    ]);
                    break;

                case 'hidangan':
                    $model = new Hidangan();
                    if ($method === 'GET') {
                        $this->json(['status' => 'ok', 'data' => $id ? $model->find($id) : $model->all()]);
                    }
                    if ($method === 'POST') {
                        $created = $model->create($input);
                        $ws = $this->emitRealtimeEvent('hidangan:created', $created);
                        $this->json(['status' => 'ok', 'data' => $created, 'realtime' => $ws], 201);
                    }
                    if ($method === 'PUT' && $id) {
                        $updated = $model->update($id, $input);
                        if (!$updated) {
                            $this->json(['status' => 'error', 'message' => 'Hidangan tidak ditemukan'], 404);
                        }
                        $ws = $this->emitRealtimeEvent('hidangan:updated', $updated);
                        $this->json(['status' => 'ok', 'data' => $updated, 'realtime' => $ws]);
                    }
                    if ($method === 'DELETE' && $id) {
                        if (!$model->delete($id)) {
                            $this->json(['status' => 'error', 'message' => 'Hidangan tidak ditemukan'], 404);
                        }
                        $ws = $this->emitRealtimeEvent('hidangan:deleted', ['id' => $id]);
                        $this->json(['status' => 'ok', 'deleted' => true, 'realtime' => $ws]);
                    }
                    break;

                case 'kategori':
                    $model = new Kategori();
                    if ($method === 'GET') {
                        $this->json(['status' => 'ok', 'data' => $model->all()]);
                    }
                    if ($method === 'POST') {
                        $created = $model->create($input);
                        $ws = $this->emitRealtimeEvent('kategori:created', $created);
                        $this->json(['status' => 'ok', 'data' => $created, 'realtime' => $ws], 201);
                    }
                    if ($method === 'PUT' && $id) {
                        $updated = $model->update($id, $input);
                        $ws = $this->emitRealtimeEvent('kategori:updated', $updated);
                        $this->json(['status' => 'ok', 'data' => $updated, 'realtime' => $ws]);
                    }
                    if ($method === 'DELETE' && $id) {
                        $model->delete($id);
                        $ws = $this->emitRealtimeEvent('kategori:deleted', ['id' => $id]);
                        $this->json(['status' => 'ok', 'deleted' => true, 'realtime' => $ws]);
                    }
                    break;

                case 'transaksi':
                    $model = new Transaksi();
                    if ($method === 'GET') {
                        $limit = isset($_GET['limit']) ? max(1, min(1000, (int) $_GET['limit'])) : 100;
                        $this->json(['status' => 'ok', 'data' => $model->recent($limit)]);
                    }
                    if ($method === 'POST') {
                        $created = $model->createWithDetails($input);
                        $ws = $this->emitRealtimeEvent('transaksi:created', $created);
                        $this->json(['status' => 'ok', 'data' => $created, 'realtime' => $ws], 201);
                    }
                    break;

                case 'users':
                case 'pengguna':
                    $model = new User();
                    if ($method === 'GET') {
                        $this->json(['status' => 'ok', 'data' => $model->all()]);
                    }
                    if ($method === 'POST') {
                        $created = $model->create($input);
                        $ws = $this->emitRealtimeEvent('user:created', $created);
                        $this->json(['status' => 'ok', 'data' => $created, 'realtime' => $ws], 201);
                    }
                    if ($method === 'DELETE' && $id) {
                        $model->delete($id);
                        $ws = $this->emitRealtimeEvent('user:deleted', ['id' => $id]);
                        $this->json(['status' => 'ok', 'deleted' => true, 'realtime' => $ws]);
                    }
                    break;

                case 'realtime':
                    $event = trim((string) ($input['event'] ?? $_GET['event'] ?? 'data:updated'));
                    $data = $input['data'] ?? $input;
                    $ws = $this->emitRealtimeEvent($event, $data);
                    $this->json(['status' => $ws['sent'] ? 'ok' : 'error', 'realtime' => $ws], $ws['sent'] ? 200 : 502);
                    break;

                default:
                    $this->json([
                        'status'    => 'ok',
                        'app'       => Config::$APP_NAME,
                        'database'  => Config::$DB_NAME,
                        'endpoints' => ['dashboard', 'hidangan', 'kategori', 'transaksi', 'pengguna', 'report', 'realtime'],
                    ]);
            }

            $this->json(['status' => 'error', 'message' => 'Method tidak diizinkan'], 405);
        } catch (Throwable $e) {
            $this->json([
                'status'  => 'error',
                'message' => Config::$DEBUG_MODE ? $e->getMessage() : 'Terjadi kesalahan server',
            ], 500);
        }
    }
}