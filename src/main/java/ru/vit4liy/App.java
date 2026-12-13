package ru.vit4liy;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import ru.vit4liy.backend.Backend;
import ru.vit4liy.backend.modules.identity.IdentityModule;
import ru.vit4liy.base.bus.BackendDataBus;
import ru.vit4liy.base.distribution.DistributionModule;
import ru.vit4liy.base.util.FileUtils;
import ru.vit4liy.base.util.Log;
import ru.vit4liy.frontend.Frontend;
import ru.vit4liy.frontend.auth.LoginResultStore;
import ru.vit4liy.frontend.data.web.services.http.AuthClientService;
import ru.vit4liy.frontend.data.web.services.http.AuthResponse;
import ru.vit4liy.frontend.data.web.services.http.HttpApiClient;
import ru.vit4liy.frontend.dialogs.LoginDialog;
import ru.vit4liy.frontend.util.AlertUtil;
import ru.vit4liy.frontend.util.AuthTokenStore;
import ru.vit4liy.it72h.lib.config.Config;
import ru.vit4liy.it72h.lib.logger.log.FileTerminalLogger;
import ru.vit4liy.it72h.lib.logger.log.Logger;

import java.io.IOException;
import java.net.Socket;
import java.net.http.HttpClient;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class App extends Application {
    private static Config CONFIG;
    private static Logger LOGGER;
    private static BackendDataBus headlessBus;
    private static final ExecutorService POOL = Executors.newVirtualThreadPerTaskExecutor();
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    private static App instance;
    private ApplicationModuleLoader moduleLoader;

    public static Config getConfig() { return CONFIG; }
    public static Logger getLogger() { return LOGGER; }
    public static App getInstance() { return instance; }
    public ApplicationModuleLoader getModuleLoader() { return moduleLoader; }
    public static ExecutorService getPool() { return POOL; }
    public static void setHeadlessBus(BackendDataBus bus) { headlessBus = bus; }
    public static BackendDataBus getHeadlessBus() { return headlessBus; }

    public BackendDataBus bus() {
        if (moduleLoader == null) {
            Log.wrn("Module loader not loaded! Can't provide data bus.");
            return null;
        }
        return moduleLoader.getBus();
    }

    public static void initHeadlessEnvironment() {
        if (CONFIG == null) {
            System.out.printf("Initialising work directory...%n");
            FileUtils.initDirectories(true, ".ith");
            System.out.printf("Directory %s successfully initialised%n", FileUtils.getBaseDir());
            System.out.println("Initialising app-config.yml...");
            CONFIG = new Config(FileUtils.getConfigPath(), "app-config.yml");
            System.out.println("app-config.yml initialized!");
            try {
                CONFIG.load();
            } catch (IOException e) {
                throw new RuntimeException("Can't load configuration from: " + FileUtils.getBaseDir(), e);
            }
            LOGGER = new FileTerminalLogger(FileUtils.getBaseDir(),
                    DateTimeFormatter.ofPattern("dd-MM-yyyy_HH_mm_ss").format(LocalDateTime.now()));
            Log.init(LOGGER, CONFIG.getBoolean("debug", false));
            System.out.println("Logger successfully initialized!");
        }
    }

    @Override
    public void start(Stage stage) throws Exception {
        instance = this;
        moduleLoader = new ApplicationModuleLoader(POOL, false, stage, getParameters());
        moduleLoader.load();
        boolean isLocal = App.getConfig().getBoolean("server.localserver", true);
        String host = isLocal ? "localhost" : App.getConfig().getString("server.remote.host", "localhost");
        int port = isLocal ? App.getConfig().getInt("web.port", 2301) : App.getConfig().getInt("server.remote.port", 2301);
        String baseUrl = "http://" + host + ":" + port;
        AuthClientService authClient = new AuthClientService(
                HttpClient.newHttpClient(), baseUrl, App.getObjectMapper());
        HttpApiClient.setAuthService(authClient);
        stage.setScene(new Scene(new StackPane()));
        LoginDialog loginDialog = new LoginDialog(authClient);
        loginDialog.initOwner(stage);
        Stage loadingStage = new Stage();
        loadingStage.initOwner(stage);
        loadingStage.initStyle(StageStyle.UNDECORATED);
        loadingStage.setTitle("Ожидание");
        ProgressIndicator progress = new ProgressIndicator();
        progress.setPrefSize(60, 60);
        Label loadingLabel = new Label("Ожидание запуска...");
        loadingLabel.setStyle("-fx-font-size: 16px;");
        VBox loadingBox = new VBox(15, progress, loadingLabel);
        loadingBox.setAlignment(javafx.geometry.Pos.CENTER);
        loadingBox.setPadding(new Insets(30, 50, 30, 50));
        loadingBox.setStyle("-fx-background-color: #f3f4f6; -fx-background-radius: 10;");
        Scene loadingScene = new Scene(loadingBox);
        loadingStage.setScene(loadingScene);
        loadingStage.setResizable(false);
        loginDialog.resultProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && newVal) {
                loginDialog.close();
                loadingStage.show();
                App.getPool().submit(() -> {
                    try {
                        Log.out("Modules initializing...");
                        boolean isLocalServer = LoginResultStore.isLocalServer();
                        String h = LoginResultStore.getHost();
                        int p = LoginResultStore.getPort();
                        Backend backend = moduleLoader.getBackend();
                        if (isLocalServer && backend == null) {
                            Platform.runLater(() -> loadingLabel.setText("Запуск локального сервера..."));
                            backend = new Backend(moduleLoader, POOL);
                            moduleLoader.addBackend(backend);
                            moduleLoader.getModule(Backend.class).run();
                            Platform.runLater(() -> loadingLabel.setText("Ожидание готовности сервера..."));
                            waitForServerReady(h, p);
                            Platform.runLater(() -> loadingLabel.setText("Ожидание инициализации IdentityModule..."));
                            waitForIdentityReady(backend);
                        } else if (isLocalServer) {
                            Platform.runLater(() -> loadingLabel.setText("Проверка локального сервера..."));
                            waitForServerReady(h, p);
                            waitForIdentityReady(backend);
                        }
                        Platform.runLater(() -> loadingLabel.setText("Авторизация..."));
                        String localBaseUrl = "http://" + h + ":" + p;
                        AuthClientService localAuthClient = new AuthClientService(
                                HttpClient.newHttpClient(), localBaseUrl, App.getObjectMapper());
                        HttpApiClient.setAuthService(localAuthClient);
                        AuthResponse ar = localAuthClient.login(
                                LoginResultStore.getUsername(),
                                LoginResultStore.getPassword(),
                                LoginResultStore.getDevice()
                        );
                        if (ar.status != 1) {
                            throw new Exception(ar.error != null ? ar.error : "Ошибка авторизации");
                        }
                        AuthTokenStore.setTokens(
                                ar.accessToken,
                                ar.refreshToken,
                                ar.user != null ? ar.user.username : LoginResultStore.getUsername(),
                                ar.user != null ? ar.user.role : "default",
                                ar.user != null ? ar.user.roleDisplayName : "default",
                                ar.user != null && ar.user.permissions != null ? ar.user.permissions : new ArrayList<>()
                        );
                        Platform.runLater(() -> loadingLabel.setText("Инициализация модулей..."));
                        moduleLoader.initBusAndDeclarations(h, p, isLocalServer);
                        Thread.sleep(1000L);
                        Platform.runLater(() -> loadingLabel.setText("Запуск распределения данных..."));
                        moduleLoader.getModule(DistributionModule.class).run();
                        Thread.sleep(1000L);
                        Platform.runLater(() -> loadingLabel.setText("Запуск интерфейса..."));
                        moduleLoader.getModule(Frontend.class).run();
                        Platform.runLater(() -> {
                            loadingStage.close();
                            stage.show();
                        });
                    } catch (Exception e) {
                        Log.err("Can't initialize modules! " + e.getMessage());
                        e.printStackTrace();
                        Platform.runLater(() -> {
                            loadingStage.close();
                            Alert alert = new Alert(Alert.AlertType.ERROR);
                            alert.setTitle("Ошибка входа");
                            alert.setHeaderText("Не удалось выполнить вход");
                            alert.setContentText(e.getMessage() != null ? e.getMessage() : "Неизвестная ошибка");
                            alert.showAndWait();
                            loginDialog.show();
                        });
                    }
                });
            }
        });
        loginDialog.setOnCloseRequest(e -> {
            if (!LoginResultStore.isLoggedIn()) {
                Platform.exit();
            }
        });
        loginDialog.show();
    }

    private void waitForServerReady(String host, int port) throws Exception {
        long deadline = System.currentTimeMillis() + 30_000L;
        while (System.currentTimeMillis() < deadline) {
            try (Socket socket = new Socket(host, port)) {
                return;
            } catch (Exception e) {
                Thread.sleep(300L);
            }
        }
        throw new Exception("Локальный сервер не запустился в течение 30 секунд");
    }

    private void waitForIdentityReady(Backend backend) throws Exception {
        long deadline = System.currentTimeMillis() + 30_000L;
        while (System.currentTimeMillis() < deadline) {
            IdentityModule identityModule = backend.getBackendModuleLoader().getIdentityModule();
            if (identityModule != null && identityModule.getSessionService() != null) {
                Thread.sleep(2000L);
                return;
            }
            Thread.sleep(300L);
        }
        throw new Exception("IdentityModule не инициализировался в течение 30 секунд. SessionService = null");
    }

    @Override
    public void stop() throws Exception {
        Log.out("Application stop requested...");
        shutdownModules();
        scheduleForcedExit();
    }

    private void shutdownModules() {
        if (moduleLoader == null) return;
        try {
            Frontend frontend = moduleLoader.getFrontend();
            if (frontend != null) frontend.shutdown();
        } catch (Exception e) {
            Log.err("Frontend shutdown error: " + e.getMessage());
        }
        try {
            DistributionModule distributionModule = moduleLoader.getDistributionModule();
            if (distributionModule != null) distributionModule.shutdown();
        } catch (Exception e) {
            Log.err("Distribution shutdown error: " + e.getMessage());
        }
        try {
            Backend backend = moduleLoader.getBackend();
            if (backend != null) backend.shutdown();
        } catch (Exception e) {
            Log.err("Backend shutdown error: " + e.getMessage());
        }
        POOL.shutdownNow();
        try {
            if (!POOL.awaitTermination(2, TimeUnit.SECONDS)) {
                Log.wrn("Executor pool did not terminate in time");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        Log.out("✅ Application shutdown sequence completed.");
    }

    private void scheduleForcedExit() {
        Thread killer = new Thread(() -> {
            try {
                Thread.sleep(3000L);
            } catch (InterruptedException ignored) {
                return;
            }
            Log.wrn("JVM still alive after shutdown, forcing exit");
            System.exit(0);
        }, "JVM-Killer");
        killer.setDaemon(true);
        killer.start();
    }

    public static void main(String[] args) {
        initHeadlessEnvironment();
        launch(args);
    }

    public static ObjectMapper getObjectMapper() {
        return objectMapper;
    }
}