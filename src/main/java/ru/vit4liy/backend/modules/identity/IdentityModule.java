package ru.vit4liy.backend.modules.identity;

import ru.vit4liy.backend.modules.data.DatabaseModule;
import ru.vit4liy.backend.modules.data.LocalDataBus;
import ru.vit4liy.backend.modules.identity.session.SessionRepository;
import ru.vit4liy.backend.modules.identity.session.SessionService;
import ru.vit4liy.backend.modules.identity.user.UserRepository;
import ru.vit4liy.backend.modules.identity.user.UserService;
import ru.vit4liy.backend.modules.token.TokenModule;
import ru.vit4liy.base.util.Log;
import ru.vit4liy.modular.Module;
import ru.vit4liy.modular.ModuleLoader;
import ru.vit4liy.modular.exception.ModuleInitializeException;
import ru.vit4liy.modular.exception.ModuleShutdownException;
import ru.vit4liy.perm.PermissionModule;
import ru.vit4liy.perm.PermissionService;
import java.util.Set;

public class IdentityModule extends Module {
    private final String adminPassword;
    private SessionService sessionService;
    private UserService userService;
    private TokenModule tokenModule;
    private PermissionService permissionService;

    public IdentityModule(ModuleLoader loader, String adminPassword) {
        super(loader);
        this.adminPassword = adminPassword;
    }

    @Override
    public void initialize() throws ModuleInitializeException {
        try {
            this.tokenModule = loader.getModule(TokenModule.class);
            PermissionModule permissionModule = loader.getModule(PermissionModule.class);
            this.permissionService = permissionModule.getPermissionService();
            DatabaseModule databaseModule = loader.getModule(DatabaseModule.class);
            waitForDatabaseReady(databaseModule);
            UserRepository userRepository = databaseModule.getUserRepository();
            SessionRepository sessionRepository = databaseModule.getSessionRepository();
            this.userService = new UserService(userRepository, permissionService);
            this.sessionService = new SessionService(this, sessionRepository, permissionService);
            LocalDataBus bus = databaseModule.getLocalDataBus();
            bus.setUserService(userService);
            bus.setSessionService(sessionService);
            adminInit();
            Log.out("Identity module initialized successfully!");
        } catch (Exception e) {
            throw new ModuleInitializeException("Failed to initialize IdentityModule: " + e);
        }
    }

    private void waitForDatabaseReady(DatabaseModule databaseModule) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 60_000L;
        while (System.currentTimeMillis() < deadline) {
            if (databaseModule.getUserRepository() != null && databaseModule.getLocalDataBus() != null) {
                return;
            }
            Thread.sleep(100L);
        }
        throw new IllegalStateException("DatabaseModule did not finish initialization within 60 seconds");
    }

    @Override
    public void shutdown() throws ModuleShutdownException {
    }

    private void adminInit() {
        try {
            if (userService.findByUsernameInternal("admin").isEmpty()) {
                String password = (adminPassword == null || adminPassword.isBlank()) ? "admin" : adminPassword;
                userService.registerAdmin(password);
                Log.out("Admin user 'admin' created successfully with role 'admin'.");
            } else {
                Log.out("Admin user already exists.");
            }
        } catch (Exception e) {
            Log.err("Failed to create admin user: " + e);
        }
    }

    public SessionService getSessionService() {
        return sessionService;
    }

    public UserService getUserService() {
        return userService;
    }

    public TokenModule getTokenModule() {
        return tokenModule;
    }

    public PermissionService getPermissionService() {
        return permissionService;
    }

    @Override
    public String moduleName() {
        return "Identity";
    }

    @Override
    protected Set<Class<? extends Module>> dependencies() {
        return Set.of(TokenModule.class, PermissionModule.class, DatabaseModule.class);
    }
}