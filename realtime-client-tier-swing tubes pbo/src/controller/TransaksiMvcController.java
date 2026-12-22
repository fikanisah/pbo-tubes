package controller;

import api.TransaksiApi;
import model.CartItem;
import view.panels.Transaksi;

import javax.swing.SwingWorker;
import java.util.ArrayList;
import java.util.List;

public class TransaksiMvcController {
    private final TransaksiApi api;
    private final Transaksi view;
    private final Runnable onTransactionSaved;
    private final List<CartItem> cart = new ArrayList<>();
    private boolean strukDicetak = false;

    public TransaksiMvcController(TransaksiApi api, Transaksi view, Runnable onTransactionSaved) {
        this.api = api;
        this.view = view;
        this.onTransactionSaved = onTransactionSaved;
    }

    public void attach() {
        view.onPenyajianOrBayarChanged(this::recalculate);
        view.onCetakStruk(() -> {
            syncFromView();
            if (cart.isEmpty()) {
                view.showError("Keranjang masih kosong.");
                return;
            }
            strukDicetak = true;
            view.setSimpanEnabled(true);
            view.showInfo("Struk dicetak. Tombol Simpan Transaksi aktif.");
        });
        view.onSimpanTransaksi(this::submitTransaksi);
        recalculate();
    }

    private void syncFromView() {
        cart.clear();
        cart.addAll(view.getCartItems());
    }

    public void addItem(int hidanganId, String nama, double harga, boolean promo) {
        for (CartItem item : cart) {
            if (item.hidanganId == hidanganId) {
                item.qty++;
                resetStrukState();
                recalculate();
                return;
            }
        }
        cart.add(new CartItem(hidanganId, nama, harga, promo, 1));
        resetStrukState();
        recalculate();
    }

    public void updateQty(int hidanganId, int delta) {
        cart.removeIf(item -> {
            if (item.hidanganId == hidanganId) {
                item.qty += delta;
                return item.qty <= 0;
            }
            return false;
        });
        resetStrukState();
        recalculate();
    }

    private void resetStrukState() {
        strukDicetak = false;
        view.setSimpanEnabled(false);
    }

    private void recalculate() {
        syncFromView();
        double subtotal = cart.stream().mapToDouble(CartItem::getSubtotal).sum();
        String penyajian = view.getSelectedPenyajian();
        double layanan = "Dine In".equalsIgnoreCase(penyajian) ? subtotal * 0.05 : 0.0;
        double pajak = (subtotal + layanan) * 0.10;
        double total = subtotal + layanan + pajak;
        double bayar = view.getUangBayar();
        double kembalian = Math.max(0.0, bayar - total);

        view.renderCart(cart, subtotal, layanan, pajak, total, kembalian);
    }

    private void submitTransaksi() {
        syncFromView();
        if (!strukDicetak || cart.isEmpty()) {
            view.showError("Cetak struk terlebih dahulu sebelum menyimpan transaksi.");
            return;
        }
        String penyajian = view.getSelectedPenyajian();
        String metode = view.getSelectedMetode();
        double bayar = view.getUangBayar();
        List<CartItem> snapshot = new ArrayList<>(cart);

        view.setSimpanEnabled(false);
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return api.storeTransaksi(penyajian, metode, bayar, snapshot);
            }

            @Override
            protected void done() {
                try {
                    String noTransaksi = get();
                    cart.clear();
                    view.resetKeranjang();
                    resetStrukState();
                    recalculate();
                    view.showInfo("Transaksi tersimpan: " + noTransaksi);
                    if (onTransactionSaved != null) {
                        onTransactionSaved.run();
                    }
                } catch (Exception ex) {
                    view.setSimpanEnabled(true);
                    view.showError("Gagal menyimpan transaksi: " + ex.getMessage());
                }
            }
        }.execute();
    }
}