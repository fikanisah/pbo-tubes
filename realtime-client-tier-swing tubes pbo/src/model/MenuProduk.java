package model;

public class MenuProduk {
    private int id;
    private String nama;
    private String kategori;
    private double hargaDasar;
    private Double hargaPromo; // null jika tidak ada promo
    private String status; // "Aktif" atau "Nonaktif"

    public MenuProduk() {}

    public MenuProduk(int id, String nama, String kategori, double hargaDasar, Double hargaPromo, String status) {
        this.id = id;
        this.nama = nama;
        this.kategori = kategori;
        this.hargaDasar = hargaDasar;
        this.hargaPromo = hargaPromo;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public double getHargaDasar() { return hargaDasar; }
    public void setHargaDasar(double hargaDasar) { this.hargaDasar = hargaDasar; }

    public Double getHargaPromo() { return hargaPromo; }
    public void setHargaPromo(Double hargaPromo) { this.hargaPromo = hargaPromo; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean hasPromo() {
        return hargaPromo != null && hargaPromo > 0;
    }

    public double getHargaAktif() {
        return hasPromo() ? hargaPromo : hargaDasar;
    }
}