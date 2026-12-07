package ru.vit4liy.backend.modules.identity;

import io.javalin.http.Context;
import ru.vit4liy.backend.modules.identity.session.SessionService;
import ru.vit4liy.backend.modules.identity.user.UserService;
import ru.vit4liy.backend.modules.token.TokenModule;
import ru.vit4liy.base.model.session.Session;
import ru.vit4liy.base.util.Log;
import ru.vit4liy.frontend.util.ClientUser;
import ru.vit4liy.jwt.JwtExtractException;
import ru.vit4liy.modular.Module;
import ru.vit4liy.modular.ModuleLoader;
import ru.vit4liy.modular.exception.ModuleInitializeException;
import ru.vit4liy.modular.exception.ModuleShutdownException;
import ru.vit4liy.rsc.DatabaseManager;

import java.util.Set;

public class IdentityModule extends Module {
    private final boolean isMySQL;
    private final String host;
    private final int port;
    private final String database;
    private final String username;
    private final String password;

    private String adminPassword;

    private SessionService sessionService;
    private UserService userService;

    private DatabaseManager databaseManager;

    public IdentityModule(ModuleLoader loader, boolean isMySQL, String host, int port, String database, String username, String password, String adminPassword) {
        super(loader);
        this.isMySQL = isMySQL;
        this.host = host;
        this.port = port;
        this.database = database;
        this.username = username;
        this.password = password;

        this.adminPassword = adminPassword;

    }

    @Override
    public void initialize() throws ModuleInitializeException {

    }

    @Override
    public void shutdown() throws ModuleShutdownException {

    }

    private void adminInit() throws Exception {
        try {
            if (userService.findByUsername(ClientUser.get(), "admin").isEmpty()) {
                if (adminPassword == null || adminPassword.isBlank()) {
                    adminPassword = "admin";
                }

                userService.register(ClientUser.get(), "admin", adminPassword, "ADMIN");
                Log.out("Пользователь 'admin' успешно создан с ролью ADMIN.");
            }
        } catch (Exception e) {
            throw new ModuleInitializeException("Не удалось создать пользователя admin при инициализации: " + e.getMessage());
        }
    }

    public Session getSession(Context ctx) throws Exception {
        TokenModule tokenModule = loader.getModule(TokenModule.class);
        String token = tokenModule.extractBearerToken(ctx);

        if (token == null || token.isBlank()) {
            throw new Exception("Отсутствует access-token в заголовке 'Authorization'");
        }

        try {
            var jwtResult = tokenModule.jwtExtractResult(token);
            String username = jwtResult.username();
            String device = jwtResult.clientTitle();

            return sessionService.findByUsername(ClientUser.get(), username).stream()
                    .filter(s -> s.getDevice().equals(device))
                    .findFirst()
                    .orElseThrow(() -> new Exception("Активная сессия для данного устройства не найдена"));

        } catch (JwtExtractException e) {
            throw new Exception("Токен невалиден или устарел: " + e.getMessage());
        }
    }

    @Override
    public String moduleName() {
        return "identity";
    }

    @Override
    protected Set<Class<? extends Module>> dependencies() {
        return Set.of(TokenModule.class);
    }
}
