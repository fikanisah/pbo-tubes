package model;

public class KeranjangItem {
    private final MenuProduk menu;
    private int qty;

    public KeranjangItem(MenuProduk menu, int qty) {
        this.menu = menu;
        this.qty = qty;
    }

    public MenuProduk getMenu() { return menu; }
    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; }

    public int getSubtotal() {
        double harga = (menu != null) ? menu.getHargaAktif() : 0.0;
        return (int) Math.round(harga * qty);
    }
}