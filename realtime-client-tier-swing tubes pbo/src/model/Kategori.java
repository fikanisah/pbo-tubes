package model;

public class Kategori {
    private int id;
    private String nama;
    private int jumlahMenu;

    public Kategori() {}

    public Kategori(int id, String nama, int jumlahMenu) {
        this.id = id;
        this.nama = nama;
        this.jumlahMenu = jumlahMenu;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public int getJumlahMenu() { return jumlahMenu; }
    public void setJumlahMenu(int jumlahMenu) { this.jumlahMenu = jumlahMenu; }
}