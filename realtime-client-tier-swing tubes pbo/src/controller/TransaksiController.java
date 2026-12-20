package controller;

import api.ApiClient;
import com.google.gson.JsonElement;
import java.io.IOException;

public class TransaksiController {

    public void tambahTransaksi() {
        System.out.println("Menambahkan transaksi Oxygen Coffee");
    }

    public double hitungTotal(double harga, int jumlah) {
        double total = harga * jumlah;
        System.out.println("Total: Rp " + total);
        return total;
    }

    public double prosesPembayaran(double total, double bayar) {
        if (bayar < total) {
            System.out.println("Uang pembayaran kurang!");
            return -1;
        }
        double kembalian = bayar - total;
        System.out.println("Kembalian: Rp " + kembalian);
        return kembalian;
    }

    public JsonElement ambilDaftarTransaksi() throws IOException {
        return ApiClient.get("transaksi");
    }

    public JsonElement simpanTransaksi(String jsonBody) throws IOException {
        return ApiClient.post("transaksi", jsonBody);
    }
}