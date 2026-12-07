package ru.vit4liy.backend.modules.token;

import io.javalin.http.Context;
import ru.vit4liy.jwt.JwtExtractException;
import ru.vit4liy.jwt.JwtManager;
import ru.vit4liy.jwt.JwtSigner;
import ru.vit4liy.modular.Module;
import ru.vit4liy.modular.ModuleLoader;
import ru.vit4liy.modular.exception.ModuleInitializeException;
import ru.vit4liy.modular.exception.ModuleShutdownException;

import java.util.Set;

public class TokenModule extends Module {
    private TokenMaster tokenMaster;
    private JwtManager jwtManager;

    public TokenModule(ModuleLoader loader) {
        super(loader);
    }

    @Override
    public void initialize() throws ModuleInitializeException {
        tokenMaster = new TokenMaster(64);
        jwtManager = new JwtManager(new JwtSigner());
    }

    @Override
    public void shutdown() throws ModuleShutdownException {

    }

    public JwtManager.JwtExtractResult jwtExtractResult(String token) throws JwtExtractException {
        if (token == null || token.isBlank())
            throw new JwtExtractException("Provided session token is null!");
        JwtManager.JwtExtractResult jwtCheckResult;
        jwtCheckResult = getJwtManager().extractToken(token);

        if(!jwtCheckResult.check()){
            throw new JwtExtractException("Provided session token is expired!");
        }

        return jwtCheckResult;
    }

    public String extractBearerToken(Context ctx) {
        String header = ctx.header("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return null;
        }
        return header.substring(7).trim();
    }

    public JwtManager getJwtManager(){ return jwtManager; }
    public TokenMaster getTokenMaster64(){ return tokenMaster; }

    @Override
    public String moduleName() {
        return "Token";
    }

    @Override
    protected Set<Class<? extends Module>> dependencies() {
        return Set.of();
    }
}

