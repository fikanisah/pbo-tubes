package controller;

public class TransaksiController {

    public void tambahTransaksi() {
        System.out.println("Menambahkan transaksi Oxygen Coffee");
    }

    public void hitungTotal(double harga, int jumlah) {
        double total = harga * jumlah;
        System.out.println("Total: Rp " + total);
    }

    public void prosesPembayaran(double total, double bayar) {
        if (bayar < total) {
            System.out.println("Uang pembayaran kurang!");
        } else {
            double kembalian = bayar - total;
            System.out.println("Kembalian: Rp " + kembalian);
        }
    }
}
