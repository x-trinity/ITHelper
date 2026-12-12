package ru.vit4liy;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Application;
import javafx.stage.Stage;
import ru.vit4liy.backend.Backend;
import ru.vit4liy.base.bus.BackendDataBus;
import ru.vit4liy.base.distribution.DistributionModule;
import ru.vit4liy.base.util.FileUtils;
import ru.vit4liy.base.util.Log;
import ru.vit4liy.frontend.Frontend;
import ru.vit4liy.it72h.lib.config.Config;
import ru.vit4liy.it72h.lib.logger.log.FileTerminalLogger;
import ru.vit4liy.it72h.lib.logger.log.Logger;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class App extends Application {
    private static Config CONFIG;
    private static Logger LOGGER;
    private static final ExecutorService POOL = Executors.newVirtualThreadPerTaskExecutor();
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    private static App instance;
    private ApplicationModuleLoader moduleLoader;

    public static Config getConfig() {
        return CONFIG;
    }

    public static Logger getLogger() {
        return LOGGER;
    }

    public static App getInstance() {
        return instance;
    }

    public ApplicationModuleLoader getModuleLoader() {
        return moduleLoader;
    }

    public static ExecutorService getPool() {
        return POOL;
    }

    public BackendDataBus bus() {
        if (moduleLoader == null) {
            Log.wrn("Module loader not loaded! Can't provide data bus.");
            return null;
        }
        return moduleLoader.getBus();
    }

    @Override
    public void start(Stage stage) throws Exception {
        instance = this;
        boolean serverMode = CONFIG.getBoolean("server.localserver", true);
        moduleLoader = new ApplicationModuleLoader(POOL, false, stage, getParameters(), serverMode);
        moduleLoader.load();
        Log.out("Modules initializing...");
        try {
            if (serverMode) {
                moduleLoader.getModule(Backend.class).run();
                Thread.sleep(4000L);
            }
            moduleLoader.initBusAndDeclarations();
            Thread.sleep(1000L);
            moduleLoader.getModule(DistributionModule.class).run();
            Thread.sleep(3000L);
            moduleLoader.getModule(Frontend.class).run();
        } catch (Exception e) {
            Log.err("Can't initialize modules! " + e.getMessage());
            shutdownModules();
            throw new RuntimeException("Can't initialize modules", e);
        }
        Log.out("✅ Modules initialized!");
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
        System.out.printf("Initialising work directory...%n");
        FileUtils.initDirectories(true, ".ith");
        System.out.printf("Directory %s successfully initialised%n", FileUtils.getBaseDir());
        System.out.println("Initialising config.yml...");
        CONFIG = new Config(FileUtils.getConfigPath(), "config.yml");
        System.out.println("config.yml initialized!");
        try {
            CONFIG.load();
        } catch (IOException e) {
            throw new RuntimeException("Can't load configuration from: " + FileUtils.getBaseDir(), e);
        }
        LOGGER = new FileTerminalLogger(FileUtils.getBaseDir(),
                DateTimeFormatter.ofPattern("dd-MM-yyyy_HH_mm_ss").format(LocalDateTime.now()));
        Log.out("Logger successfully initialized!");
        launch(args);
    }

    public static ObjectMapper getObjectMapper() {
        return objectMapper;
    }
}