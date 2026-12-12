package ru.vit4liy.backend.modules.web.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;
import ru.vit4liy.backend.modules.identity.IdentityModule;
import ru.vit4liy.base.model.session.Session;
import ru.vit4liy.base.model.user.Client;
import ru.vit4liy.base.model.user.User;
import ru.vit4liy.it72h.lib.config.Config;
import ru.vit4liy.perm.Permissible;
import ru.vit4liy.perm.PermissionService;
import x.trinity.jwt.JwtExtractException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AuthController extends ApiController {
    private final IdentityModule identityModule;

    public AuthController(Javalin app, IdentityModule identityModule) {
        super(app);
        this.identityModule = identityModule;
    }

    @Override
    protected void initEndpoints() {
        post("/login", this::login);
        post("/refresh", this::refresh);
        post("/logout", this::logout);
        get("/me", this::me);
    }

    @Override
    protected String path() {
        return "api/auth";
    }

    private List<String> collectAllPermissions(PermissionService ps, String roleKey) {
        List<String> result = new ArrayList<>();
        collectPermissionsRecursive(ps, roleKey, new HashSet<>(), result);
        return result;
    }

    private void collectPermissionsRecursive(PermissionService ps, String roleKey, Set<String> visited, List<String> result) {
        if (roleKey == null || roleKey.isEmpty() || visited.contains(roleKey)) return;
        visited.add(roleKey);

        List<String> directPerms = ps.getPermissionConfig().getStringList("groups." + roleKey + ".permissions");
        if (directPerms != null) {
            for (String perm : directPerms) {
                if (!result.contains(perm)) {
                    result.add(perm);
                }
            }
        }

        List<String> inherits = ps.getPermissionConfig().getStringList("groups." + roleKey + ".inherits");
        if (inherits != null) {
            for (String parentRole : inherits) {
                collectPermissionsRecursive(ps, parentRole, visited, result);
            }
        }
    }

    private void login(Context ctx) {
        try {
            Map<String, String> body = ctx.bodyAsClass(Map.class);
            String username = body.get("username");
            String password = body.get("password");
            String device = body.get("device");
            if (device == null || device.isBlank()) {
                device = "unknown-device";
            }
            Session session = identityModule.getSessionService().authenticate(username, password, device);
            User user = identityModule.getUserService().findByUsernameInternal(username).orElseThrow();
            String accessToken = identityModule.getSessionService().generateAccessToken(user, new Client(device));

            PermissionService ps = identityModule.getPermissionService();
            Permissible permissible = () -> user.getRole();
            String roleDisplayName = ps.getRoleDisplayName(permissible);
            List<String> allPermissions = collectAllPermissions(ps, user.getRole());

            ctx.json(Map.of(
                    "status", 1,
                    "user", Map.of(
                            "username", user.getUsername(),
                            "role", user.getRole(),
                            "roleDisplayName", roleDisplayName != null ? roleDisplayName : user.getRole(),
                            "permissions", allPermissions
                    ),
                    "access_token", accessToken,
                    "refresh_token", session.getRefreshToken(),
                    "token_type", "Bearer",
                    "expires_in", 3600
            ));
            ctx.status(200);
        } catch (Exception e) {
            ctx.status(401);
            ctx.json(Map.of("status", 0, "error", e.getMessage()));
        }
    }

    private void refresh(Context ctx) {
        try {
            Map<String, String> body = ctx.bodyAsClass(Map.class);
            String refreshToken = body.get("refresh_token");
            if (refreshToken == null || refreshToken.isBlank()) {
                throw new Exception("Refresh token is missing!");
            }
            Session session = identityModule.getSessionService().findByRefreshToken(refreshToken)
                    .orElseThrow(() -> new Exception("Invalid refresh token!"));
            User user = identityModule.getUserService().findByUsernameInternal(session.getUsername()).orElseThrow();
            String newRefreshToken = identityModule.getTokenModule().getTokenMaster64().generate();
            session.setRefreshToken(newRefreshToken);
            identityModule.getSessionService().updateSession(session);
            String newAccessToken = identityModule.getSessionService().generateAccessToken(user, new Client(session.getDevice()));

            PermissionService ps = identityModule.getPermissionService();
            Permissible permissible = () -> user.getRole();
            String roleDisplayName = ps.getRoleDisplayName(permissible);
            List<String> allPermissions = collectAllPermissions(ps, user.getRole());

            ctx.json(Map.of(
                    "status", 1,
                    "user", Map.of(
                            "username", user.getUsername(),
                            "role", user.getRole(),
                            "roleDisplayName", roleDisplayName != null ? roleDisplayName : user.getRole(),
                            "permissions", allPermissions
                    ),
                    "access_token", newAccessToken,
                    "refresh_token", newRefreshToken,
                    "token_type", "Bearer",
                    "expires_in", 3600
            ));
            ctx.status(200);
        } catch (Exception e) {
            ctx.status(401);
            ctx.json(Map.of("status", 0, "error", e.getMessage()));
        }
    }

    private void logout(Context ctx) {
        try {
            String token = identityModule.getTokenModule().extractBearerToken(ctx);
            if (token == null || token.isBlank()) {
                throw new Exception("Access token is missing!");
            }
            var jwtResult = identityModule.getTokenModule().jwtExtractResult(token);
            String username = jwtResult.username();
            String device = jwtResult.clientTitle();
            identityModule.getSessionService().revokeByUsernameAndDevice(username, device);
            ctx.json(Map.of("status", 1, "message", "Logged out successfully"));
            ctx.status(200);
        } catch (Exception e) {
            ctx.status(401);
            ctx.json(Map.of("status", 0, "error", e.getMessage()));
        }
    }

    private void me(Context ctx) {
        try {
            String token = identityModule.getTokenModule().extractBearerToken(ctx);
            if (token == null || token.isBlank()) {
                throw new Exception("Access token is missing!");
            }
            var jwtResult = identityModule.getTokenModule().jwtExtractResult(token);
            String username = jwtResult.username();
            User user = identityModule.getUserService().findByUsernameInternal(username).orElseThrow();
            ctx.json(Map.of(
                    "status", 1,
                    "user", Map.of(
                            "username", user.getUsername(),
                            "role", user.getRole()
                    )
            ));
            ctx.status(200);
        } catch (JwtExtractException e) {
            ctx.status(401);
            ctx.json(Map.of("status", 0, "error", "Invalid or expired token"));
        } catch (Exception e) {
            ctx.status(500);
            ctx.json(Map.of("status", 0, "error", e.getMessage()));
        }
    }
}