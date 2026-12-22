package controller;

import java.util.Locale;

public class TransaksiController {

    public static final double SERVICE_RATE_DINE_IN = 0.05;
    public static final double TAX_RATE = 0.10;

    public void tambahTransaksi() {
        System.out.println("Menambahkan transaksi Oxygen Coffee");
    }

    public double hitungSubtotal(double harga, int jumlah) {
        if (harga < 0 || jumlah <= 0) {
            return 0.0;
        }
        return harga * jumlah;
    }

    public double hitungTotal(double harga, int jumlah) {
        return hitungTotal(harga, jumlah, false);
    }

    public double hitungTotal(double harga, int jumlah, boolean dineIn) {
        double subtotal = hitungSubtotal(harga, jumlah);
        long layanan = dineIn ? Math.round(subtotal * SERVICE_RATE_DINE_IN) : 0L;
        long pajak = Math.round((subtotal + layanan) * TAX_RATE);
        double total = subtotal + layanan + pajak;

        System.out.printf(
            Locale.of("id", "ID"),
            "Subtotal: Rp %.0f | Layanan: Rp %d | Pajak: Rp %d | Total: Rp %.0f%n",
            subtotal, layanan, pajak, total
        );
        return total;
    }

    public double prosesPembayaran(double total, double bayar) {
        if (total < 0) {
            System.out.println("Total transaksi tidak valid.");
            return 0.0;
        }
        if (bayar < total) {
            double kurang = total - bayar;
            System.out.printf(Locale.of("id", "ID"), "Uang pembayaran kurang Rp %.0f!%n", kurang);
            return -1.0;
        }
        double kembalian = bayar - total;
        System.out.printf(Locale.of("id", "ID"), "Kembalian: Rp %.0f%n", kembalian);
        return kembalian;
    }
}