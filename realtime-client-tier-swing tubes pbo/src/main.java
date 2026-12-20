import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import controller.LoginController;
import view.panels.Login;

public class main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(null, "MAIN JAVA BERHASIL DIJALANKAN");
            try {
                UIManager.setLookAndFeel(new FlatLightLaf());
            } catch (Exception e) {
                e.printStackTrace();
            }

            Login loginPanel = new Login();

            JFrame loginFrame = new JFrame("Login - Oksigen Coffee");
            loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            loginFrame.setContentPane(loginPanel);
            loginFrame.setSize(500, 550);
            loginFrame.setResizable(false);
            loginFrame.setLocationRelativeTo(null);

            new LoginController(loginPanel, loginFrame);

            loginFrame.setVisible(true);
        });
    }
}