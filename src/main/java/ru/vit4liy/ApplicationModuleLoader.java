package ru.vit4liy;

import javafx.application.Application;
import javafx.stage.Stage;
import ru.vit4liy.backend.Backend;
import ru.vit4liy.base.bus.BackendDataBus;
import ru.vit4liy.base.distribution.DistributionModule;
import ru.vit4liy.base.util.Log;
import ru.vit4liy.frontend.Frontend;
import ru.vit4liy.frontend.data.web.WebBackendDataBus;
import ru.vit4liy.it72h.lib.logger.output.Color;
import ru.vit4liy.modular.ModuleLoader;
import java.util.concurrent.ExecutorService;

public class ApplicationModuleLoader extends ModuleLoader {
    private Backend backend;
    private Frontend frontend;
    private BackendDataBus bus;
    private DistributionModule distributionModule;
    private final Stage primaryStage;
    private final Application.Parameters parameters;

    public ApplicationModuleLoader(ExecutorService pool, boolean pluginsIncluded, Stage primaryStage, Application.Parameters parameters) {
        super(pool, pluginsIncluded);
        this.primaryStage = primaryStage;
        this.parameters = parameters;
    }

    private void declaration(ExecutorService pool, Stage primaryStage, Application.Parameters parameters) {
        this.frontend = new Frontend(this, pool, primaryStage, parameters);
    }

    @Override
    protected void loadStandardModules() {
        declaration(pool, primaryStage, parameters);
        modules.put(Frontend.class, frontend);
    }

    public void addBackend(Backend backend) {
        this.backend = backend;
        modules.put(Backend.class, backend);
    }

    public Backend getBackend() {
        return backend;
    }

    public Frontend getFrontend() {
        return frontend;
    }

    public void initBusAndDeclarations(String host, int port, boolean isLocal) {
        Log.out("Initializing data bus...");
        if (isLocal) {
            bus = backend.getBackendModuleLoader().getDatabaseModule().getLocalDataBus();
        } else {
            bus = new WebBackendDataBus(host, port);
        }
        this.distributionModule = new DistributionModule(this, bus);
        modules.put(DistributionModule.class, distributionModule);
        Log.out("Data bus initialized: " + (isLocal ? (Color.YELLOW + "Localserver") : (Color.PURPLE + "Remote")));
    }

    public BackendDataBus getBus() {
        return bus;
    }

    public DistributionModule getDistributionModule() {
        return distributionModule;
    }
}