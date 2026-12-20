package model;

public class MenuProduk {
    private final int id;
    private final String namaMenu;
    private final String kategori;
    private final int hargaNormal;
    private final Integer hargaPromo;

    public MenuProduk(int id, String namaMenu, String kategori, int hargaNormal, Integer hargaPromo) {
        this.id = id;
        this.namaMenu = namaMenu;
        this.kategori = kategori;
        this.hargaNormal = hargaNormal;
        this.hargaPromo = hargaPromo;
    }

    public int getId() { return id; }
    public String getNamaMenu() { return namaMenu; }
    public String getKategori() { return kategori; }
    public int getHargaNormal() { return hargaNormal; }
    public Integer getHargaPromo() { return hargaPromo; }
    public boolean hasPromo() { return hargaPromo != null && hargaPromo > 0 && hargaPromo < hargaNormal; }
    public int getHargaAktif() { return hasPromo() ? hargaPromo : hargaNormal; }
}