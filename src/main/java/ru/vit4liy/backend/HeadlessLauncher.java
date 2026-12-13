package ru.vit4liy.backend;

import ru.vit4liy.base.util.FileUtils;
import ru.vit4liy.base.util.Log;
import ru.vit4liy.it72h.lib.config.Config;
import ru.vit4liy.it72h.lib.logger.log.FileTerminalLogger;
import ru.vit4liy.it72h.lib.logger.log.Logger;
import ru.vit4liy.modular.ModuleLoader;

import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HeadlessLauncher {
    public static void main(String[] args) {
        System.out.println("Starting INVC Headless Backend Server...");
        try {
            System.out.println("Initialising work directory...");
            FileUtils.initDirectories(true, ".ith");
            System.out.println("Directory " + FileUtils.getBaseDir() + " successfully initialised");

            System.out.println("Initialising app-config.yml...");
            Config config = new Config(FileUtils.getConfigPath(), "app-config.yml");
            config.load();

            Logger logger = new FileTerminalLogger(FileUtils.getBaseDir(),
                    DateTimeFormatter.ofPattern("dd-MM-yyyy_HH_mm_ss").format(LocalDateTime.now()));
            Log.init(logger, config.getBoolean("debug", false));
            System.out.println("Logger successfully initialized!");

            ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor();

            ModuleLoader dummyLoader = new ModuleLoader(pool, false) {
                @Override
                protected void loadStandardModules() {}
            };

            Backend backend = new Backend(dummyLoader, pool);

            Log.out("Initializing Backend module...");
            backend.run();

            int port = config.getInt("web.port", 2301);
            waitForServerReady("localhost", port);

            System.out.println("✅ Backend server started successfully on port " + port);
            System.out.println("Press Ctrl+C to stop the server.");

            CountDownLatch latch = new CountDownLatch(1);
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("Shutdown hook triggered. Stopping backend...");
                try {
                    backend.shutdown();
                } catch (Exception e) {
                    System.err.println("Error during backend shutdown: " + e.getMessage());
                }
                pool.shutdownNow();
                latch.countDown();
            }));

            latch.await();
        } catch (Exception e) {
            System.err.println("Failed to start headless backend: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void waitForServerReady(String host, int port) throws Exception {
        long deadline = System.currentTimeMillis() + 30_000L;
        while (System.currentTimeMillis() < deadline) {
            try (Socket socket = new Socket(host, port)) {
                return;
            } catch (Exception e) {
                Thread.sleep(300L);
            }
        }
        throw new Exception("Backend server did not start within 30 seconds");
    }
}