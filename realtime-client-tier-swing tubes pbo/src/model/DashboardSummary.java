package model;

import java.util.Collections;
import java.util.List;

public class DashboardSummary {
    public final int totalTransaksi;
    public final double totalPendapatan;
    public final int totalHidangan;
    public final int totalStok;
    public final List<TransaksiItem> riwayat;

    public DashboardSummary(
        int totalTransaksi,
        double totalPendapatan,
        int totalHidangan,
        List<TransaksiItem> riwayat
    ) {
        this(totalTransaksi, totalPendapatan, totalHidangan, totalHidangan, riwayat);
    }

    public DashboardSummary(
        int totalTransaksi,
        double totalPendapatan,
        int totalHidangan,
        int totalStok,
        List<TransaksiItem> riwayat
    ) {
        this.totalTransaksi = totalTransaksi;
        this.totalPendapatan = totalPendapatan;
        this.totalHidangan = totalHidangan;
        this.totalStok = totalStok;
        this.riwayat = riwayat != null ? riwayat : Collections.emptyList();
    }
}