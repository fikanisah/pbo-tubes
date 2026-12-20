package model;

public class TransaksiItem {
    private final String noTransaksi;
    private final String metodeBayar;
    private final double totalBayar;

    public TransaksiItem(String noTransaksi, String metodeBayar, double totalBayar) {
        this.noTransaksi = noTransaksi;
        this.metodeBayar = metodeBayar;
        this.totalBayar = totalBayar;
    }

    public String getNoTransaksi() {
        return noTransaksi;
    }

    public String getMetodeBayar() {
        return metodeBayar;
    }

    public double getTotalBayar() {
        return totalBayar;
    }
}