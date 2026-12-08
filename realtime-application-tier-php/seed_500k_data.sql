USE `oxygen_coffee_db`;

DROP PROCEDURE IF EXISTS `sp_seed_500k_transaksi`;

DELIMITER $$

CREATE PROCEDURE `sp_seed_500k_transaksi`(IN p_target INT)
BEGIN
    DECLARE v_i INT DEFAULT 1;
    DECLARE v_batch INT DEFAULT 1000;
    DECLARE v_start_id BIGINT DEFAULT 1;

    SET @OLD_FOREIGN_KEY_CHECKS = @@FOREIGN_KEY_CHECKS;
    SET @OLD_UNIQUE_CHECKS = @@UNIQUE_CHECKS;
    SET @OLD_AUTOCOMMIT = @@AUTOCOMMIT;

    SET FOREIGN_KEY_CHECKS = 0;
    SET UNIQUE_CHECKS = 0;
    SET AUTOCOMMIT = 0;

    SELECT COALESCE(MAX(`id`), 0) + 1 INTO v_start_id FROM `transaksi`;

    DROP TEMPORARY TABLE IF EXISTS `tmp_seed_seq`;
    CREATE TEMPORARY TABLE `tmp_seed_seq` (
        `n` INT NOT NULL PRIMARY KEY
    ) ENGINE=InnoDB;

    SET v_i = 1;
    WHILE v_i <= p_target DO
        INSERT INTO `tmp_seed_seq` (`n`) VALUES (v_i);
        SET v_i = v_i + 1;
    END WHILE;

    SET v_i = 0;
    WHILE v_i < p_target DO
        INSERT INTO `transaksi` (
            `no_transaksi`,
            `tanggal`,
            `waktu`,
            `id_user`,
            `id_kategori_penyajian`,
            `id_metode_pembayaran`,
            `total_transaksi`,
            `total_biaya_layanan`,
            `total_pajak_restoran`,
            `total_bayar`
        )
        SELECT
            CONCAT('TR-SEED-', DATE_FORMAT(DATE_ADD('2026-01-01', INTERVAL (s.n MOD 335) DAY), '%Y%m%d'), '-', LPAD(v_start_id + s.n - 1, 7, '0')) AS `no_transaksi`,
            DATE_ADD('2026-01-01', INTERVAL (s.n MOD 335) DAY) AS `tanggal`,
            SEC_TO_TIME(28800 + (s.n MOD 50000)) AS `waktu`,
            COALESCE((SELECT MIN(`id`) FROM `user`), 1) AS `id_user`,
            COALESCE((SELECT MIN(`id`) FROM `kategori_penyajian`), 1) AS `id_kategori_penyajian`,
            COALESCE((SELECT MIN(`id`) FROM `metode_pembayaran`), 1) AS `id_metode_pembayaran`,
            ROUND(15000 + ((s.n * 37) MOD 135000), 2) AS `total_transaksi`,
            ROUND((15000 + ((s.n * 37) MOD 135000)) * 0.05, 2) AS `total_biaya_layanan`,
            ROUND((15000 + ((s.n * 37) MOD 135000)) * 0.10, 2) AS `total_pajak_restoran`,
            ROUND((15000 + ((s.n * 37) MOD 135000)) * 1.15, 2) AS `total_bayar`
        FROM `tmp_seed_seq` s
        WHERE s.n > v_i AND s.n <= LEAST(v_i + v_batch, p_target);

        COMMIT;
        SET v_i = v_i + v_batch;
    END WHILE;

    DROP TEMPORARY TABLE IF EXISTS `tmp_seed_seq`;

    SET FOREIGN_KEY_CHECKS = @OLD_FOREIGN_KEY_CHECKS;
    SET UNIQUE_CHECKS = @OLD_UNIQUE_CHECKS;
    SET AUTOCOMMIT = @OLD_AUTOCOMMIT;
END$$

DELIMITER ;

CALL `sp_seed_500k_transaksi`(500000);

DROP PROCEDURE IF EXISTS `sp_seed_500k_transaksi`;

SELECT COUNT(*) AS `total_transaksi_sekarang` FROM `transaksi`;