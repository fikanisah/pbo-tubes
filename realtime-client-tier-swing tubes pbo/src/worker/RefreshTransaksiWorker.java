package worker;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.SwingWorker;
import model.TransaksiItem;

public class RefreshTransaksiWorker extends SwingWorker<List<TransaksiItem>, Void> {

    private final Supplier<List<TransaksiItem>> loader;
    private final Consumer<List<TransaksiItem>> onSuccess;
    private final Consumer<Throwable> onError;

    public RefreshTransaksiWorker(
            Supplier<List<TransaksiItem>> loader,
            Consumer<List<TransaksiItem>> onSuccess,
            Consumer<Throwable> onError
    ) {
        this.loader = loader;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    protected List<TransaksiItem> doInBackground() throws Exception {
        return loader.get();
    }

    @Override
    protected void done() {
        try {
            List<TransaksiItem> result = get();
            if (onSuccess != null) {
                onSuccess.accept(result);
            }
        } catch (Exception ex) {
            if (onError != null) {
                Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                onError.accept(cause);
            }
        }
    }
}