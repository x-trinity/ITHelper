package ru.vit4liy.frontend.auth;

import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import ru.vit4liy.App;
import ru.vit4liy.frontend.data.web.services.http.AuthClientService;
import ru.vit4liy.frontend.dialogs.LoginDialog;
import ru.vit4liy.modular.Module;
import ru.vit4liy.modular.ModuleLoader;
import ru.vit4liy.modular.exception.ModuleInitializeException;
import ru.vit4liy.modular.exception.ModuleShutdownException;
import java.net.http.HttpClient;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CountDownLatch;

public class LoginModule extends Module {
    private final Stage primaryStage;

    public LoginModule(ModuleLoader loader, Stage primaryStage) {
        super(loader);
        this.primaryStage = primaryStage;
    }

    @Override
    protected Set<Class<? extends Module>> dependencies() {
        return Set.of();
    }

    @Override
    public void initialize() throws ModuleInitializeException {
        try {
            CountDownLatch latch = new CountDownLatch(1);
            final boolean[] loginSuccess = {false};

            Platform.runLater(() -> {
                try {
                    if (primaryStage.getScene() == null) {
                        primaryStage.setScene(new Scene(new StackPane()));
                    }

                    boolean isLocal = App.getConfig().getBoolean("server.localserver", true);
                    String host = isLocal ? "localhost" : App.getConfig().getString("server.remote.host", "localhost");
                    int port = isLocal ? App.getConfig().getInt("web.port", 2301) : App.getConfig().getInt("server.remote.port", 2301);
                    String baseUrl = "http://" + host + ":" + port;

                    AuthClientService authClient = new AuthClientService(
                            HttpClient.newHttpClient(), baseUrl, App.getObjectMapper());
                    LoginDialog dialog = new LoginDialog(authClient);
                    dialog.initOwner(primaryStage);

                    Optional<Boolean> result = dialog.showAndWait();
                    if (result.isPresent() && result.get()) {
                        loginSuccess[0] = true;
                    } else {
                        LoginResultStore.clear();
                    }
                } catch (Exception e) {
                    App.getLogger().out(ru.vit4liy.it72h.lib.logger.output.Output.of(
                            ru.vit4liy.it72h.lib.logger.output.OutputPreset.ERROR,
                            "Login dialog error: " + e.getMessage()));
                    LoginResultStore.clear();
                } finally {
                    latch.countDown();
                }
            });

            latch.await();

            if (!loginSuccess[0] && !LoginResultStore.isLoggedIn()) {
                Platform.exit();
                throw new ModuleInitializeException("Login cancelled");
            }
        } catch (ModuleInitializeException e) {
            throw e;
        } catch (Exception e) {
            throw new ModuleInitializeException("Login failed: " + e.getMessage());
        }
    }

    @Override
    public void shutdown() throws ModuleShutdownException {
    }

    @Override
    public String moduleName() {
        return "Login";
    }
}