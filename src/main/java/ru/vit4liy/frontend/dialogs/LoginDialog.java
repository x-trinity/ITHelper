package ru.vit4liy.frontend.dialogs;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import ru.vit4liy.App;
import ru.vit4liy.frontend.data.web.services.http.AuthClientService;
import ru.vit4liy.frontend.data.web.services.http.AuthResponse;
import ru.vit4liy.frontend.util.AlertUtil;
import ru.vit4liy.frontend.util.AuthTokenStore;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;

public class LoginDialog extends Dialog<Boolean> {
    private final AuthClientService authService;

    public LoginDialog(AuthClientService authService) {
        this.authService = authService;
        setTitle("Вход в систему");
        setHeaderText("Параметры подключения");
        setResizable(false);

        ButtonType loginButtonType = new ButtonType("Войти", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(loginButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        boolean isLocal = App.getConfig().getBoolean("server.localserver", true);
        String defaultHost = isLocal ? "localhost" : App.getConfig().getString("server.remote.host", "localhost");
        int defaultPort = isLocal ? App.getConfig().getInt("web.port", 2301) : App.getConfig().getInt("server.remote.port", 2301);

        CheckBox cbLocalServer = new CheckBox("Локальное размещение");
        cbLocalServer.setSelected(isLocal);

        TextField tfHost = new TextField(defaultHost);
        tfHost.setPromptText("IP-адрес сервера");
        tfHost.setDisable(isLocal);

        TextField tfPort = new TextField(String.valueOf(defaultPort));
        tfPort.setPromptText("Порт");
        tfPort.setDisable(isLocal);

        cbLocalServer.selectedProperty().addListener((obs, oldVal, newVal) -> {
            tfHost.setDisable(newVal);
            tfPort.setDisable(newVal);
        });

        TextField tfUsername = new TextField();
        tfUsername.setPromptText("admin");

        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Пароль");

        TextField tfDevice = new TextField(getDefaultDeviceName());
        tfDevice.setPromptText("Имя устройства");

        grid.add(cbLocalServer, 0, 0, 2, 1);
        grid.add(new Label("Сервер:"), 0, 1);
        grid.add(tfHost, 1, 1);
        grid.add(new Label("Порт:"), 0, 2);
        grid.add(tfPort, 1, 2);
        grid.add(new Label("Логин:"), 0, 3);
        grid.add(tfUsername, 1, 3);
        grid.add(new Label("Пароль:"), 0, 4);
        grid.add(pfPassword, 1, 4);
        grid.add(new Label("Устройство:"), 0, 5);
        grid.add(tfDevice, 1, 5);

        getDialogPane().setContent(grid);
        Platform.runLater(tfUsername::requestFocus);

        setOnShown(e -> {
            if (getOwner() != null && ((Stage) getOwner()).isShowing()) {
                Stage owner = (Stage) getOwner();
                setX(owner.getX() + (owner.getWidth() - getWidth()) / 2);
                setY(owner.getY() + (owner.getHeight() - getHeight()) / 2);
            } else {
                Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
                setX((screenBounds.getWidth() - getWidth()) / 2);
                setY((screenBounds.getHeight() - getHeight()) / 2);
            }
        });

        Button loginButton = (Button) getDialogPane().lookupButton(loginButtonType);
        loginButton.setDisable(true);

        tfUsername.textProperty().addListener((obs, old, newVal) -> validate(loginButton, tfUsername, pfPassword));
        pfPassword.textProperty().addListener((obs, old, newVal) -> validate(loginButton, tfUsername, pfPassword));

        loginButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            event.consume();
            String username = tfUsername.getText().trim();
            String password = pfPassword.getText();
            String device = tfDevice.getText().trim();

            if (username.isBlank() || password.isBlank()) {
                AlertUtil.error("Ошибка", "Логин и пароль обязательны!");
                return;
            }

            if (device.isBlank()) {
                device = getDefaultDeviceName();
            }

            loginButton.setDisable(true);
            loginButton.setText("Вход...");

            String finalDevice = device;
            boolean finalIsLocal = cbLocalServer.isSelected();
            String host = finalIsLocal ? "localhost" : tfHost.getText().trim();
            int port;
            try {
                port = finalIsLocal ? App.getConfig().getInt("web.port", 2301) : Integer.parseInt(tfPort.getText().trim());
            } catch (NumberFormatException ex) {
                port = finalIsLocal ? App.getConfig().getInt("web.port", 2301) : defaultPort;
            }

            String newBaseUrl = "http://" + host + ":" + port;
            authService.setBaseUrl(newBaseUrl);

            int finalPort = port;

            if (finalIsLocal) {
                ru.vit4liy.frontend.auth.LoginResultStore.set(
                        true, finalIsLocal, host, finalPort,
                        username, password, finalDevice
                );
                setResult(true);
                close();
            } else {
                CompletableFuture.runAsync(() -> {
                    try {
                        AuthResponse ar = authService.login(username, password, finalDevice);
                        Platform.runLater(() -> {
                            if (ar.status == 1) {
                                App.getConfig().set("server.localserver", finalIsLocal);
                                if (!finalIsLocal) {
                                    App.getConfig().set("server.remote.host", tfHost.getText().trim());
                                    App.getConfig().set("server.remote.port", finalPort);
                                }
                                try {
                                    App.getConfig().save();
                                } catch (Exception ignored) {
                                }

                                AuthTokenStore.setTokens(
                                        ar.accessToken,
                                        ar.refreshToken,
                                        ar.user != null ? ar.user.username : username,
                                        ar.user != null ? ar.user.role : "default",
                                        ar.user != null ? ar.user.roleDisplayName : "default",
                                        ar.user != null ? ar.user.permissions : new ArrayList<>()
                                );

                                ru.vit4liy.frontend.auth.LoginResultStore.set(
                                        true, finalIsLocal, host, finalPort,
                                        username, password, finalDevice
                                );
                                setResult(true);
                                close();
                            } else {
                                AlertUtil.error("Ошибка входа", ar.error != null ? ar.error : "Неизвестная ошибка сервера");
                                resetLoginButton(loginButton, pfPassword);
                            }
                        });
                    } catch (Exception e) {
                        Platform.runLater(() -> {
                            String msg = e.getMessage();
                            AlertUtil.error("Ошибка входа", msg != null ? msg : "Сетевая ошибка или сервер недоступен");
                            resetLoginButton(loginButton, pfPassword);
                        });
                    }
                });
            }
        });

        setResultConverter(dialogButton -> dialogButton == ButtonType.CANCEL ? false : null);
    }

    private void validate(Button loginButton, TextField tfUsername, PasswordField pfPassword) {
        loginButton.setDisable(tfUsername.getText().trim().isBlank() || pfPassword.getText().isBlank());
    }

    private void resetLoginButton(Button loginButton, PasswordField pfPassword) {
        loginButton.setDisable(false);
        loginButton.setText("Войти");
        pfPassword.clear();
        pfPassword.requestFocus();
    }

    private String getDefaultDeviceName() {
        try {
            String user = System.getProperty("user.name");
            String host = InetAddress.getLocalHost().getHostName();
            return user + "@" + host;
        } catch (Exception e) {
            return "pc-client";
        }
    }
}