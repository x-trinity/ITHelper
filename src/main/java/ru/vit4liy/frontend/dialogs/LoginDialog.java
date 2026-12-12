package ru.vit4liy.frontend.dialogs;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import ru.vit4liy.frontend.data.web.services.http.AuthClientService;
import ru.vit4liy.frontend.data.web.services.http.AuthResponse;
import ru.vit4liy.frontend.util.AlertUtil;
import ru.vit4liy.frontend.util.AuthTokenStore;

import java.net.InetAddress;
import java.util.concurrent.CompletableFuture;

public class LoginDialog extends Dialog<Boolean> {
    private final AuthClientService authService;

    public LoginDialog(AuthClientService authService) {
        this.authService = authService;
        setTitle("Вход в систему");
        setHeaderText("Введите учётные данные");
        setResizable(false);

        ButtonType loginButtonType = new ButtonType("Войти", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(loginButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField tfUsername = new TextField();
        tfUsername.setPromptText("admin");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Пароль");
        TextField tfDevice = new TextField(getDefaultDeviceName());
        tfDevice.setPromptText("Имя устройства");

        grid.add(new Label("Логин:"), 0, 0);
        grid.add(tfUsername, 1, 0);
        grid.add(new Label("Пароль:"), 0, 1);
        grid.add(pfPassword, 1, 1);
        grid.add(new Label("Устройство:"), 0, 2);
        grid.add(tfDevice, 1, 2);

        getDialogPane().setContent(grid);
        Platform.runLater(tfUsername::requestFocus);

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
            CompletableFuture.runAsync(() -> {
                try {
                    AuthResponse ar = authService.login(username, password, finalDevice);
                    Platform.runLater(() -> {
                        if (ar.status == 1) {
                            AuthTokenStore.setTokens(
                                    ar.accessToken,
                                    ar.refreshToken,
                                    ar.user != null ? ar.user.username : username,
                                    ar.user != null ? ar.user.role : "default"
                            );
                            setResult(true);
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
        });

        setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.CANCEL) {
                return false;
            }
            return null;
        });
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