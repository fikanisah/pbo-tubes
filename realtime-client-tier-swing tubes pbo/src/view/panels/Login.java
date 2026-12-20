package view.panels;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class Login extends JPanel {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    public Login() {
        setLayout(new GridBagLayout());
        setBackground(Color.WHITE);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(0, 1, 10, 10));
        panel.setPreferredSize(new Dimension(320, 260));
        panel.setBackground(Color.WHITE);

        JLabel title = new JLabel("LOGIN OKSIGEN COFFEE");
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel lblUsername = new JLabel("Username");
        txtUsername = new JTextField();

        JLabel lblPassword = new JLabel("Password");
        txtPassword = new JPasswordField();

        btnLogin = new JButton("MASUK");

        panel.add(title);
        panel.add(lblUsername);
        panel.add(txtUsername);
        panel.add(lblPassword);
        panel.add(txtPassword);
        panel.add(btnLogin);

        add(panel);
    }

    public String getUsername() {
        return txtUsername.getText().trim();
    }

    public String getPassword() {
        return new String(txtPassword.getPassword());
    }

    public void addLoginListener(ActionListener listener) {
        btnLogin.addActionListener(listener);
    }

    public void clearPassword() {
        txtPassword.setText("");
    }

    public void setLoading(boolean loading) {
        btnLogin.setEnabled(!loading);
        btnLogin.setText(loading ? "Memproses..." : "MASUK");
    }

    public void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }
}
