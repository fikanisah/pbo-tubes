<?php

require_once __DIR__ . '/../config/Config.php';
require_once __DIR__ . '/../model/Transaksi.php';

class TransaksiDao {
    private PDO $pdo;

    public function __construct(?PDO $pdo = null) {
        if ($pdo !== null) {
            $this->pdo = $pdo;
            return;
        }

        $dsn = sprintf(
            'mysql:host=%s;port=%s;dbname=%s;charset=%s',
            Config::$DB_HOST,
            Config::$DB_PORT,
            Config::$DB_NAME,
            Config::$DB_CHARSET
        );

        $this->pdo = new PDO($dsn, Config::$DB_USER, Config::$DB_PASS, [
            PDO::ATTR_ERRMODE            => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
        ]);
    }

    private function resolveMetodeId(mixed $metode): int {
        if (is_int($metode) || (is_string($metode) && ctype_digit($metode))) {
            return (int)$metode;
        }

        $key = strtolower(trim((string)$metode));
        try {
            $stmt = $this->pdo->prepare(
                'SELECT id FROM metode_pembayaran WHERE LOWER(nama_metode) = :nama OR LOWER(nama) = :nama LIMIT 1'
            );
            $stmt->execute([':nama' => $key]);
            $id = $stmt->fetchColumn();
            if ($id !== false) {
                return (int)$id;
            }
        } catch (Throwable $ignored) {
        }

        return match ($key) {
            'qris'     => 2,
            'transfer' => 3,
            default    => 1,
        };
    }

    public function insert(Transaksi $trx): int {
        $this->pdo->beginTransaction();
        try {
            $metodeRaw = $trx->id_metode_pembayaran ?? $trx->metode_bayar ?? 1;
            $metodeId  = $this->resolveMetodeId($metodeRaw);
            $total     = (float)($trx->total_transaksi ?? $trx->total_bayar ?? 0);
            $status    = (string)($trx->status ?? 'Lunas');

            $stmt = $this->pdo->prepare(
                'INSERT INTO transaksi (no_transaksi, id_metode_pembayaran, total_transaksi, status)
                 VALUES (:no_transaksi, :id_metode_pembayaran, :total_transaksi, :status)'
            );
            $stmt->execute([
                ':no_transaksi'         => $trx->no_transaksi,
                ':id_metode_pembayaran' => $metodeId,
                ':total_transaksi'      => $total,
                ':status'               => $status,
            ]);

            $trxId = (int)$this->pdo->lastInsertId();

            if (!empty($trx->items)) {
                $stmtItem = $this->pdo->prepare(
                    'INSERT INTO detail_transaksi (transaksi_id, menu_id, qty, harga_satuan, subtotal)
                     VALUES (:transaksi_id, :menu_id, :qty, :harga_satuan, :subtotal)'
                );
                foreach ($trx->items as $item) {
                    $qty = (int)($item['qty'] ?? 1);
                    $harga = (float)($item['harga_satuan'] ?? 0);
                    $stmtItem->execute([
                        ':transaksi_id' => $trxId,
                        ':menu_id'      => (int)($item['menu_id'] ?? 0),
                        ':qty'          => $qty,
                        ':harga_satuan' => $harga,
                        ':subtotal'     => (float)($item['subtotal'] ?? ($qty * $harga)),
                    ]);
                }
            }

            $this->pdo->commit();
            $trx->id = $trxId;
            return $trxId;
        } catch (Throwable $e) {
            $this->pdo->rollBack();
            throw $e;
        }
    }

    /** @return array<int, array<string, mixed>> */
    private function tableColumns(string $table): array {
        try {
            $stmt = $this->pdo->query("SHOW COLUMNS FROM `{$table}`");
            return $stmt ? $stmt->fetchAll(PDO::FETCH_COLUMN) : [];
        } catch (Throwable $ignored) {
            return [];
        }
    }

    public function getAll(int $limit = 50): array {
        $trxCols = $this->tableColumns('transaksi');
        $mpCols  = $this->tableColumns('metode_pembayaran');

        $kodeExpr = in_array('no_transaksi', $trxCols, true)
            ? 't.no_transaksi'
            : (in_array('kode_transaksi', $trxCols, true) ? 't.kode_transaksi' : 'CAST(t.id AS CHAR)');

        $totalExpr = in_array('total_transaksi', $trxCols, true)
            ? 't.total_transaksi'
            : (in_array('total', $trxCols, true) ? 't.total' : '0');

        $tanggalExpr = in_array('created_at', $trxCols, true)
            ? 't.created_at'
            : (in_array('tanggal', $trxCols, true) ? 't.tanggal' : 'NULL');

        $statusExpr = in_array('status', $trxCols, true)
            ? "COALESCE(t.status, 'Lunas')"
            : "'Lunas'";

        $joinSql = '';
        $metodeExpr = in_array('id_metode_pembayaran', $trxCols, true)
            ? 'CAST(t.id_metode_pembayaran AS CHAR)'
            : "'Cash'";

        if (!empty($mpCols) && in_array('id_metode_pembayaran', $trxCols, true)) {
            $namaCol = null;
            foreach (['nama_metode', 'nama', 'metode', 'label', 'name'] as $cand) {
                if (in_array($cand, $mpCols, true)) {
                    $namaCol = $cand;
                    break;
                }
            }
            if ($namaCol !== null) {
                $joinSql = 'LEFT JOIN metode_pembayaran mp ON mp.id = t.id_metode_pembayaran';
                $metodeExpr = "COALESCE(mp.`{$namaCol}`, CAST(t.id_metode_pembayaran AS CHAR))";
            }
        }

        $sql = "SELECT
                t.id,
                {$kodeExpr} AS kode_transaksi,
                {$kodeExpr} AS no_transaksi,
                {$tanggalExpr} AS tanggal,
                {$tanggalExpr} AS created_at,
                {$metodeExpr} AS metode_pembayaran,
                {$statusExpr} AS status,
                {$totalExpr} AS total,
                {$totalExpr} AS total_transaksi
             FROM transaksi t
             {$joinSql}
             ORDER BY t.id DESC
             LIMIT :limit";

        $stmt = $this->pdo->prepare($sql);
        $stmt->bindValue(':limit', $limit, PDO::PARAM_INT);
        $stmt->execute();
        return $stmt->fetchAll();
    }

    public function updateStatus(int $id, string $status): bool {
        $stmt = $this->pdo->prepare(
            'UPDATE transaksi SET status = :status WHERE id = :id'
        );
        $stmt->execute([
            ':status' => $status,
            ':id'     => $id,
        ]);
        return $stmt->rowCount() > 0;
    }
}