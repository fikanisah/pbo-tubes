
package controller;

import api.LoginApi;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.Locale;

import javax.swing.JFrame;
import javax.swing.SwingWorker;

import view.MainFrame;
import view.panels.Login;

public class LoginController {

    private final Login view;
    private final JFrame loginFrame;
    private final LoginApi loginApi;

    public LoginController(Login view, JFrame loginFrame) {

        this.view = view;
        this.loginFrame = loginFrame;
        this.loginApi = new LoginApi();

        this.view.addLoginListener(e -> prosesLogin());
    }

    private void prosesLogin() {

        String username = view.getUsername();
        String password = view.getPassword();

        if (username.isEmpty() || password.isEmpty()) {

            view.showMessage(
                "Username dan password wajib diisi."
            );

            return;
        }

        view.setLoading(true);

        new SwingWorker<JsonElement, Void>() {

            @Override
            protected JsonElement doInBackground()
                    throws IOException {

                return loginApi.login(username, password);
            }

            @Override
            protected void done() {

                view.setLoading(false);

                try {

                    JsonElement response = get();

                    if (response == null ||
                        !response.isJsonObject()) {

                        view.showMessage(
                            "Respons server tidak valid."
                        );

                        return;
                    }

                    JsonObject result = response.getAsJsonObject();

                    String status = result.has("status")
                        ? result.get("status").getAsString()
                        : "error";

                    String message = result.has("message")
                        ? result.get("message").getAsString()
                        : "Login gagal.";

                    if ("success".equals(status)) {

                        String usernameLogin = username;
                        String role = "";

                        if (result.has("data")
                                && result.get("data").isJsonObject()) {

                            JsonObject user =
                                result.getAsJsonObject("data");

                            if (user.has("username")
                                    && !user.get("username").isJsonNull()) {

                                usernameLogin =
                                    user.get("username").getAsString();
                            }

                            if (user.has("role")
                                    && !user.get("role").isJsonNull()) {

                                role =
                                    user.get("role").getAsString();
                            }
                        }

                        if (role == null || role.trim().isEmpty()) {

                            view.showMessage(
                                "Role pengguna tidak ditemukan. "
                                + "Hubungi administrator."
                            );

                            return;
                        }

                        String roleLogin = role.trim()
                            .toLowerCase(Locale.ROOT);

                        if (!roleLogin.equals("admin")
                                && !roleLogin.equals("kasir")
                                && !roleLogin.equals("cashier")) {

                            view.showMessage(
                                "Role pengguna tidak dikenali: " + role
                            );

                            return;
                        }

                        view.showMessage(
                            "Selamat datang, " + usernameLogin
                            + " (" + roleLogin + ")"
                        );

                        loginFrame.dispose();

                        MainFrame mainFrame = new MainFrame(roleLogin);

                        mainFrame.setVisible(true);

                    } else {

                        view.clearPassword();

                        view.showMessage(message);
                    }

                } catch (Exception e) {

                    view.showMessage(
                        "Tidak dapat menghubungi server.\n"
                        + "Periksa Apache, PHP, dan koneksi database.\n\n"
                        + e.getMessage()
                    );
                }
            }

        }.execute();
    }
}
