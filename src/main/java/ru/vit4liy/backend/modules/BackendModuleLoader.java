package ru.vit4liy.backend.modules;

import ru.vit4liy.backend.modules.data.DatabaseModule;
import ru.vit4liy.backend.modules.identity.IdentityModule;
import ru.vit4liy.backend.modules.token.TokenModule;
import ru.vit4liy.backend.modules.web.WebModule;
import ru.vit4liy.base.util.FileUtils;
import ru.vit4liy.base.util.Log;
import ru.vit4liy.it72h.lib.config.Config;
import ru.vit4liy.modular.ModuleLoader;
import ru.vit4liy.perm.PermissionModule;

import java.util.concurrent.ExecutorService;

public class BackendModuleLoader extends ModuleLoader {
    private Config config;
    private boolean done = false;

    public BackendModuleLoader(ExecutorService pool, boolean pluginsIncluded) {
        super(pool, pluginsIncluded);
        this.config = new Config(FileUtils.getConfigPath(), "app-config.yml");
        try {
            this.config.load();
        } catch (Exception e) {
            throw new RuntimeException("Can't load backend configuration", e);
        }
    }

    public Config getConfig() {
        return config;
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
                config.getString("database.type", "SQLite").equalsIgnoreCase("MySQL"),
                config.getString("database.host", "localhost"),
                config.getInt("database.port", 3306),
                config.getString("database.name", "database"),
                config.getString("database.user", "root"),
                config.getString("database.pass", "")
        ));
        Log.out("Database module loaded successfully!");

        String adminPassword = config.getString("admin.password", "admin");
        modules.put(IdentityModule.class, new IdentityModule(this, adminPassword));
        Log.out("Identity module loaded successfully!");

        modules.put(WebModule.class, new WebModule(this));
        Log.out("Web module loaded successfully!");
        done = true;
    }

    public DatabaseModule getDatabaseModule() {
        try { return getModule(DatabaseModule.class); }
        catch (ClassNotFoundException e) {
            Log.err("DatabaseModule not found");
        }
        return null;
    }

    public PermissionModule getPermissionModule() {
        try { return getModule(PermissionModule.class); }
        catch (ClassNotFoundException e) {
            Log.err("PermissionModule not found");
        }
        return null;
    }

    public IdentityModule getIdentityModule() {
        try { return getModule(IdentityModule.class); }
        catch (ClassNotFoundException e) {
            Log.err("IdentityModule not found");
        }
        return null;
    }

    public TokenModule getTokenModule() {
        try { return getModule(TokenModule.class); }
        catch (ClassNotFoundException e) {
            Log.err("TokenModule not found");
        }
        return null;
    }

    public WebModule getWebModule() {
        try { return getModule(WebModule.class); }
        catch (ClassNotFoundException e) {
            Log.err("WebModule not found");
        }
        return null;
    }

    public boolean isDone() {
        return done;
    }
}