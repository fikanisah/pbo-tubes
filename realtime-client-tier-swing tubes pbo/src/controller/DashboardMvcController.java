package controller;

import api.DashboardApi;
import model.DashboardSummary;
import view.panels.Dashboard;
import ws.PosWebSocketClient;
import ws.RealtimeStatusBus;

import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

public class DashboardMvcController {
    private final DashboardApi api;
    private final Dashboard view;
    private final String wsUrl;
    private PosWebSocketClient wsClient;

    public DashboardMvcController(DashboardApi api, Dashboard view, String wsUrl) {
        this.api = api;
        this.view = view;
        this.wsUrl = wsUrl;
    }

    public void attach() {
        view.onRefresh(this::loadDashboard);
        loadDashboard();

        wsClient = new PosWebSocketClient(
            wsUrl,
            payload -> {
                if (payload.contains("transaction.created")
                        || payload.contains("stock.updated")
                        || payload.contains("transaksi_baru")
                        || payload.contains("transaksi_updated")) {
                    SwingUtilities.invokeLater(this::loadDashboard);
                }
            },
            connected -> {
                RealtimeStatusBus.setConnected(connected);
                SwingUtilities.invokeLater(() -> view.setRealtimeConnected(connected));
            }
        );
        wsClient.connect();
    }

    public void loadDashboard() {
        new SwingWorker<DashboardSummary, Void>() {
            @Override
            protected DashboardSummary doInBackground() throws Exception {
                return api.fetchDashboardSummary();
            }

            @Override
            protected void done() {
                try {
                    DashboardSummary summary = get();
                    view.renderSummary(summary);
                } catch (Exception ex) {
                    view.showError("Gagal memuat dashboard: " + ex.getMessage());
                }
            }
        }.execute();
    }

    public void dispose() {
        RealtimeStatusBus.setConnected(false);
        if (wsClient != null) {
            wsClient.close();
        }
    }
}