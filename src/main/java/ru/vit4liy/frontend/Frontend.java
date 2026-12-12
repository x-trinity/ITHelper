package ru.vit4liy.frontend;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import ru.vit4liy.App;
import ru.vit4liy.base.util.Log;
import ru.vit4liy.frontend.data.web.services.http.AuthClientService;
import ru.vit4liy.frontend.data.web.services.http.HttpApiClient;
import ru.vit4liy.frontend.dialogs.ImportFileDialog;
import ru.vit4liy.frontend.dialogs.LoginDialog;
import ru.vit4liy.frontend.util.AlertUtil;
import ru.vit4liy.frontend.util.ApplicationFeatures;
import ru.vit4liy.frontend.util.AuthTokenStore;
import ru.vit4liy.frontend.util.ClientUser;
import ru.vit4liy.modular.Module;
import ru.vit4liy.modular.ModuleLoader;
import ru.vit4liy.modular.exception.ModuleInitializeException;
import ru.vit4liy.modular.exception.ModuleShutdownException;
import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ExecutorService;

public class Frontend extends Module {
    private final static String TITLE = "ITHelper Beta, версия 0.16 — Инструмент сисадмина";
    private final ExecutorService pool;
    private MainController mainController;
    private final Stage primaryStage;
    private final Application.Parameters parameters;
    private static final int SINGLE_INSTANCE_PORT = 45678;
    private static ServerSocket serverSocket;

    public Frontend(ModuleLoader loader, ExecutorService pool, Stage primaryStage, Application.Parameters parameters) {
        super(loader);
        this.pool = pool;
        this.primaryStage = primaryStage;
        this.parameters = parameters;
    }

    @Override
    public void initialize() throws ModuleInitializeException {
        Log.out("Frontend initializing...");
        try {
            serverSocket = new ServerSocket(SINGLE_INSTANCE_PORT);
            startSingleInstanceListener();
        } catch (IOException e) {
            sendFilePathToRunningInstance();
            Platform.exit();
            return;
        }

        var fxmlLocation = App.class.getResource("/ru/vit4liy/frontend/main-view.fxml");
        if (fxmlLocation == null) {
            Log.err("Can't find main-view.fxml!");
            throw new IllegalStateException("Can't find main-view.fxml!");
        }

        FXMLLoader fxmlLoader = new FXMLLoader(fxmlLocation);
        Scene scene;
        try {
            scene = new Scene(fxmlLoader.load(), 1100, 650);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Log.out("Scene loaded successfully!");
        String theme = App.getConfig().getString("theme", "light");
        if ("dark".equalsIgnoreCase(theme)) {
            scene.getRoot().getStyleClass().add("dark");
        } else {
            scene.getRoot().getStyleClass().remove("dark");
        }

        this.mainController = fxmlLoader.getController();
        scene.getStylesheets().add(App.class.getResource("/ru/vit4liy/frontend/main.css").toExternalForm());
        primaryStage.setTitle(TITLE);
        primaryStage.setScene(scene);

        Image icon = new Image(Objects.requireNonNull(App.class.getResourceAsStream("/invc.png")));
        if (icon != null) {
            primaryStage.getIcons().add(icon);
        } else {
            Log.wrn("Icon file not found!");
        }

        if (!AuthTokenStore.isLoggedIn()) {
            AuthClientService authClient = buildAuthClient();
            HttpApiClient.setAuthService(authClient);
            LoginDialog loginDialog = new LoginDialog(authClient);
            loginDialog.initOwner(primaryStage);
            Optional<Boolean> result = loginDialog.showAndWait();
            if (result.isEmpty() || !result.get()) {
                Log.out("Login cancelled. Exiting.");
                Platform.exit();
                return;
            }
            Log.out("User logged in: " + AuthTokenStore.getCurrentUsername() + " (" + AuthTokenStore.getCurrentRoleDisplayName() + ")");
        }

        if (this.mainController != null) {
            this.mainController.applyPermissions();
            this.mainController.updateUserInfo();
        }

        primaryStage.show();
        Log.out("Stage has shown!");

        var args = parameters.getRaw();
        if (!args.isEmpty()) {
            String filePath = args.get(0);
            Platform.runLater(() -> showImportDialog(filePath));
        }
        Log.out("✅ Frontend initialized successfully!");
    }

    private AuthClientService buildAuthClient() {
        boolean local = App.getConfig().getBoolean("server.localserver", true);
        String host = local ? "localhost" : App.getConfig().getString("server.remote.host", "localhost");
        int port = local ? App.getConfig().getInt("web.port", 2301) : App.getConfig().getInt("server.remote.port", 2301);
        String baseUrl = "http://" + host + ":" + port;
        return new AuthClientService(java.net.http.HttpClient.newHttpClient(), baseUrl, App.getObjectMapper());
    }

    public void refreshData() {
        if (mainController != null) {
            mainController.refreshAllTabs();
        }
    }

    public void logout() {
        if (mainController != null) {
            mainController.clearAllData();
        }
        AuthTokenStore.clear();

        App.getPool().submit(() -> {
            try {
                AuthClientService authClient = buildAuthClient();
                authClient.logout();
            } catch (Exception e) {
                Log.wrn("Logout network error (ignored): " + e.getMessage());
            }
        });

        Platform.runLater(() -> {
            primaryStage.hide();

            AuthClientService authClient = buildAuthClient();
            HttpApiClient.setAuthService(authClient);
            LoginDialog loginDialog = new LoginDialog(authClient);
            loginDialog.initOwner(primaryStage);

            Optional<Boolean> result = loginDialog.showAndWait();
            if (result.isEmpty() || !result.get()) {
                Platform.exit();
            } else {
                Log.out("User logged in again: " + AuthTokenStore.getCurrentUsername());
                if (this.mainController != null) {
                    this.mainController.applyPermissions();
                    this.mainController.updateUserInfo();
                    this.mainController.refreshAllTabs();
                }
                primaryStage.show();
            }
        });
    }

    @Override
    public void shutdown() throws ModuleShutdownException {
        Log.out("Frontend shutting down...");
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            Log.wrn("Single instance socket close error: " + e.getMessage());
        }
        try {
            if (AuthTokenStore.isLoggedIn()) {
                AuthClientService authClient = buildAuthClient();
                authClient.logout();
            }
        } catch (Exception e) {
            Log.wrn("Logout error: " + e.getMessage());
        }
        AuthTokenStore.clear();
    }

    @Override
    public String moduleName() {
        return "Frontend";
    }

    @Override
    protected Set<Class<? extends Module>> dependencies() {
        return Set.of();
    }

    private void startSingleInstanceListener() {
        Log.out("Started single instance listener on port %d".formatted(SINGLE_INSTANCE_PORT));
        Thread listener = new Thread(() -> {
            while (!serverSocket.isClosed()) {
                try {
                    Socket client = serverSocket.accept();
                    BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream(), "UTF-8"));
                    String filePath = reader.readLine();
                    Log.out("Start reading new ITH-file: %s".formatted(filePath));
                    client.close();
                    if (filePath != null && !filePath.isBlank()) {
                        final String path = filePath;
                        Platform.runLater(() -> {
                            primaryStage.setIconified(false);
                            primaryStage.toFront();
                            primaryStage.requestFocus();
                            showImportDialog(path);
                        });
                    }
                } catch (IOException e) {
                    break;
                }
            }
        }, "SingleInstanceListener");
        listener.setDaemon(true);
        listener.start();
    }

    private void sendFilePathToRunningInstance() {
        Log.out("Application already launched! Sending data to main instance!");
        var args = parameters.getRaw();
        if (args.isEmpty()) return;
        try (Socket socket = new Socket("localhost", SINGLE_INSTANCE_PORT);
             PrintWriter writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true)) {
            writer.println(args.get(0));
        } catch (IOException e) {
            Log.err("Can't send data to main instance: " + e.getMessage());
        }
    }

    private void showImportDialog(String filePath) {
        ImportFileDialog dialog = new ImportFileDialog(filePath);
        if (primaryStage != null) {
            dialog.initOwner(primaryStage);
        }
        dialog.showAndWait().ifPresent(action -> {
            ApplicationFeatures.runAsync(() -> {
                try {
                    File file = new File(filePath);
                    if (!file.exists()) {
                        Platform.runLater(() -> AlertUtil.error("Ошибка", "Файл не найден: " + filePath));
                        return;
                    }
                    switch (action) {
                        case OVERWRITE -> App.getInstance().getModuleLoader().getDistributionModule().getImportService().importAll(ClientUser.get(), file, true);
                        case APPEND -> App.getInstance().getModuleLoader().getDistributionModule().getImportService().importAll(ClientUser.get(), file, false);
                    }
                    Platform.runLater(() -> {
                        AlertUtil.info("Успех", "Данные успешно импортированы из файла:\n" + file.getName());
                        refreshData();
                    });
                } catch (Exception e) {
                    Platform.runLater(() -> AlertUtil.errorWithStack("Ошибка импорта", e));
                }
            });
        });
    }
}