package ru.vit4liy.backend.modules;

import ru.vit4liy.App;
import ru.vit4liy.backend.modules.data.DatabaseModule;
import ru.vit4liy.backend.modules.identity.IdentityModule;
import ru.vit4liy.backend.modules.token.TokenModule;
import ru.vit4liy.backend.modules.web.WebModule;
import ru.vit4liy.base.util.Log;
import ru.vit4liy.it72h.lib.config.Config;
import ru.vit4liy.it72h.lib.logger.log.Logger;
import ru.vit4liy.it72h.lib.logger.output.Output;
import ru.vit4liy.it72h.lib.logger.output.OutputPreset;
import ru.vit4liy.modular.ModuleLoader;
import ru.vit4liy.perm.PermissionModule;
import ru.vit4liy.base.util.FileUtils;
import java.util.concurrent.ExecutorService;

public class BackendModuleLoader extends ModuleLoader {
    private static final Config CONFIG = App.getConfig();
    private static final Logger LOGGER = App.getLogger();
    private boolean done = false;

    public BackendModuleLoader(ExecutorService pool, boolean pluginsIncluded) {
        super(pool, pluginsIncluded);
    }

    @Override
    protected void loadStandardModules() {
        Log.out("Loading backend modules...");

        modules.put(PermissionModule.class, new PermissionModule(this, FileUtils.getBaseDir()));
        Log.out("Permission module loaded successfully!");

        modules.put(TokenModule.class, new TokenModule(this));
        Log.out("Token module loaded successfully!");

        modules.put(DatabaseModule.class, new DatabaseModule(
                this,
                CONFIG.getString("database.type", "SQLite").equalsIgnoreCase("MySQL"),
                CONFIG.getString("database.host", "localhost"),
                CONFIG.getInt("database.port", 3306),
                CONFIG.getString("database.name", "database"),
                CONFIG.getString("database.user", "root"),
                CONFIG.getString("database.pass", "")
        ));
        Log.out("Database module loaded successfully!");

        String adminPassword = CONFIG.getString("admin.password", "admin");
        modules.put(IdentityModule.class, new IdentityModule(this, adminPassword));
        Log.out("Identity module loaded successfully!");

        modules.put(WebModule.class, new WebModule(this));
        Log.out("Web module loaded successfully!");

        done = true;
    }

    public DatabaseModule getDatabaseModule() {
        try { return getModule(DatabaseModule.class); }
        catch (ClassNotFoundException e) {
            LOGGER.out(Output.of(OutputPreset.ERROR, "DatabaseModule not found"));
        }
        return null;
    }

    public PermissionModule getPermissionModule() {
        try { return getModule(PermissionModule.class); }
        catch (ClassNotFoundException e) {
            LOGGER.out(Output.of(OutputPreset.ERROR, "PermissionModule not found"));
        }
        return null;
    }

    public IdentityModule getIdentityModule() {
        try { return getModule(IdentityModule.class); }
        catch (ClassNotFoundException e) {
            LOGGER.out(Output.of(OutputPreset.ERROR, "IdentityModule not found"));
        }
        return null;
    }

    public TokenModule getTokenModule() {
        try { return getModule(TokenModule.class); }
        catch (ClassNotFoundException e) {
            LOGGER.out(Output.of(OutputPreset.ERROR, "TokenModule not found"));
        }
        return null;
    }

    public WebModule getWebModule() {
        try { return getModule(WebModule.class); }
        catch (ClassNotFoundException e) {
            LOGGER.out(Output.of(OutputPreset.ERROR, "WebModule not found"));
        }
        return null;
    }

    public boolean isDone() {
        return done;
    }
}