<?php

require_once __DIR__ . '/../dao/LaporanDao.php';

class LaporanService
{
    private LaporanDao $laporanDao;

    public function __construct(?LaporanDao $laporanDao = null)
    {
        $this->laporanDao = $laporanDao ?? new LaporanDao();
    }

    public function tampilkanLaporan(
        string $keyword = '',
        string $tanggal = ''
    ): array {
        return $this->laporanDao->getLaporan(
            trim($keyword),
            trim($tanggal)
        );
    }

    public function tampilkanDetail(int $id): array
    {
        if ($id <= 0) {
            return [];
        }

        return $this->laporanDao->getDetail($id);
    }
}