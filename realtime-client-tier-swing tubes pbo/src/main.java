import api.ApiClient;
import com.google.gson.JsonElement;
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import view.MainFrame;

public class main {
    public static void main(String[] args) {

        // Tes koneksi Java ke PHP API dan MySQL
        System.out.println("=== TES KONEKSI DATABASE ===");

        try {
            JsonElement hasil = ApiClient.get("/dashboard");

            System.out.println("KONEKSI BERHASIL!");
            System.out.println("Data dari database:");
            System.out.println(hasil.toString());

        } catch (Exception e) {
            System.out.println("KONEKSI GAGAL!");
            System.out.println(e.getMessage());
            e.printStackTrace();
        }

        // Menjalankan aplikasi Swing
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(new FlatLightLaf());
            } catch (Exception ignored) {
            }

            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
