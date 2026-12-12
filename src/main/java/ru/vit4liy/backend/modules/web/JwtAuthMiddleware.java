package ru.vit4liy.backend.modules.web;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import ru.vit4liy.backend.modules.identity.IdentityModule;
import ru.vit4liy.backend.modules.token.TokenModule;
import ru.vit4liy.base.model.user.User;
import ru.vit4liy.jwt.JwtExtractException;
import ru.vit4liy.perm.Permissible;

import java.sql.SQLException;
import java.util.Map;

public class JwtAuthMiddleware implements Handler {
    private final IdentityModule identityModule;

    public JwtAuthMiddleware(IdentityModule identityModule) {
        this.identityModule = identityModule;
    }

    @Override
    public void handle(Context ctx) {
        String path = ctx.path();

        if (path.startsWith("/api/auth/login") || path.startsWith("/api/auth/refresh")) {
            return;
        }

        TokenModule tokenModule = identityModule.getTokenModule();
        String token = tokenModule.extractBearerToken(ctx);

        if (token == null || token.isBlank()) {
            ctx.status(401);
            ctx.json(Map.of("status", 0, "error", "Access token is missing"));
            ctx.skipRemainingHandlers();
            return;
        }

        try {
            var jwtResult = tokenModule.jwtExtractResult(token);
            String username = jwtResult.username();
            String device = jwtResult.clientTitle();

            User user = identityModule.getUserService().findByUsernameInternal(username).orElse(null);
            if (user == null) {
                ctx.status(401);
                ctx.json(Map.of("status", 0, "error", "User not found"));
                ctx.skipRemainingHandlers();
                return;
            }

            CurrentUserHolder.set(new JwtPermissible(user));
        } catch (JwtExtractException e) {
            ctx.status(401);
            ctx.json(Map.of("status", 0, "error", "Invalid or expired token"));
            ctx.skipRemainingHandlers();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            CurrentUserHolder.clear();
        }
    }

    private static class JwtPermissible implements Permissible {
        private final User user;

        public JwtPermissible(User user) {
            this.user = user;
        }

        @Override
        public String getGroupKey() {
            return user.getRole();
        }
    }
}