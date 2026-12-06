
package controller;

public class DashboardController {

    public void tampilkanRingkasan() {
        System.out.println("Memuat dashboard Oxygen Coffee");
    }

    public void hitungPendapatan(double[] transaksi) {
        double total = 0;

        for (double nilai : transaksi) {
            total += nilai;
        }

        System.out.println("Total pendapatan: Rp " + total);
    }
}
