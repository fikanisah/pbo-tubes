package model;

public class CartItem {
    public final int hidanganId;
    public final String nama;
    public final double harga;
    public final boolean promo;
    public int qty;

    public CartItem(int hidanganId, String nama, double harga, boolean promo, int qty) {
        this.hidanganId = hidanganId;
        this.nama = nama;
        this.harga = harga;
        this.promo = promo;
        this.qty = qty;
    }

    public double getSubtotal() {
        return harga * qty;
    }
}