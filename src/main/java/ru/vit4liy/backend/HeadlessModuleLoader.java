package ru.vit4liy.backend;

import ru.vit4liy.modular.ModuleLoader;
import java.util.concurrent.ExecutorService;

public class HeadlessModuleLoader extends ModuleLoader {
    public HeadlessModuleLoader(ExecutorService pool) {
        super(pool, false);
    }

    @Override
    protected void loadStandardModules() {
    }

    public void addBackend(Backend backend) {
        modules.put(Backend.class, backend);
    }
}