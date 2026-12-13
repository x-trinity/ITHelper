package ru.vit4liy.frontend;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import ru.vit4liy.App;
import ru.vit4liy.backend.Backend;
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
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.lang.management.ManagementFactory;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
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

        CountDownLatch latch = new CountDownLatch(1);
        final Exception[] initError = new Exception[1];

        Platform.runLater(() -> {
            try {
                loadAndShowScene();
            } catch (Exception e) {
                initError[0] = e;
            } finally {
                latch.countDown();
            }
        });

        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ModuleInitializeException("Frontend initialization interrupted");
        }

        if (initError[0] != null) {
            throw new ModuleInitializeException("Frontend UI initialization failed: " + initError[0].getMessage());
        }

        Log.out("✅ Frontend initialized successfully!");
    }

    private void loadAndShowScene() throws IOException {
        var fxmlLocation = App.class.getResource("/ru/vit4liy/frontend/main-view.fxml");
        if (fxmlLocation == null) {
            Log.err("Can't find main-view.fxml!");
            throw new IllegalStateException("Can't find main-view.fxml!");
        }
        FXMLLoader fxmlLoader = new FXMLLoader(fxmlLocation);
        Scene scene = new Scene(fxmlLoader.load(), 1100, 650);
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
        LoginResultStoreClear();
        App.getPool().submit(() -> {
            try {
                AuthClientService authClient = buildAuthClient();
                HttpApiClient.setAuthService(authClient);
                authClient.logout();
            } catch (Exception e) {
                Log.wrn("Logout network error (ignored): " + e.getMessage());
            }
            Platform.runLater(this::restartApplication);
        });
    }

    private void LoginResultStoreClear() {
        try {
            ru.vit4liy.frontend.auth.LoginResultStore.clear();
        } catch (Exception ignored) {
        }
    }

    private void restartApplication() {
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            Log.wrn("Single instance socket close error: " + e.getMessage());
        }
        try {
            Backend backend = App.getInstance().getModuleLoader().getBackend();
            if (backend != null) {
                backend.shutdown();
            }
        } catch (Exception e) {
            Log.wrn("Backend shutdown before restart error: " + e.getMessage());
        }
        try {
            String javaBin = Paths.get(System.getProperty("java.home"), "bin", "java").toString();
            if (System.getProperty("os.name").toLowerCase().contains("win")) {
                javaBin += ".exe";
            }
            List<String> command = new ArrayList<>();
            command.add(javaBin);

            List<String> jvmArgs = ManagementFactory.getRuntimeMXBean().getInputArguments();
            boolean hasModulePath = false;
            boolean hasAddModules = false;

            for (String arg : jvmArgs) {
                if (!arg.startsWith("-agentlib:jdwp") && !arg.startsWith("-javaagent:")) {
                    command.add(arg);
                    if (arg.startsWith("--module-path")) hasModulePath = true;
                    if (arg.startsWith("--add-modules")) hasAddModules = true;
                }
            }

            String classpath = System.getProperty("java.class.path");
            if (classpath != null && !classpath.isEmpty()) {
                command.add("-cp");
                command.add(classpath);
            }

            if (!hasModulePath) {
                String javafxModulePath = System.getProperty("javafx.module.path");
                if (javafxModulePath != null && !javafxModulePath.isBlank()) {
                    command.add("--module-path");
                    command.add(javafxModulePath);
                }
            }

            if (!hasAddModules) {
                command.add("--add-modules");
                command.add("javafx.controls,javafx.fxml,javafx.graphics");
            }

            command.add("ru.vit4liy.Launcher");

            Log.out("Restart command: " + String.join(" ", command));
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.inheritIO();
            pb.directory(new File(System.getProperty("user.dir")));
            Process process = pb.start();
            Log.out("✅ New process started (PID: " + process.pid() + "), exiting current...");
            Thread.sleep(2000);
            System.exit(0);
        } catch (Exception e) {
            Log.err("Failed to restart application: " + e.getMessage());
            e.printStackTrace();
            AlertUtil.errorWithStack("Ошибка перезапуска", e);
        }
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
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(client.getInputStream(), "UTF-8"));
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
             PrintWriter writer = new PrintWriter(
                     new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true)) {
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
                        case OVERWRITE -> App.getInstance()
                                .getModuleLoader()
                                .getDistributionModule()
                                .getImportService()
                                .importAll(ClientUser.get(), file, true);
                        case APPEND -> App.getInstance()
                                .getModuleLoader()
                                .getDistributionModule()
                                .getImportService()
                                .importAll(ClientUser.get(), file, false);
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