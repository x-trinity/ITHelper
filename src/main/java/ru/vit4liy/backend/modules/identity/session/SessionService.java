package ru.vit4liy.backend.modules.identity.session;

import ru.vit4liy.backend.modules.identity.IdentityModule;
import ru.vit4liy.base.ServiceHash;
import ru.vit4liy.base.bus.services.SessionBusService;
import ru.vit4liy.base.model.session.Session;
import ru.vit4liy.base.model.user.Client;
import ru.vit4liy.base.model.user.ClientUserPair;
import ru.vit4liy.base.model.user.User;
import ru.vit4liy.jwt.JwtBuildException;
import ru.vit4liy.perm.PermissionService;
import ru.vit4liy.rsc.repository.EntityRepository;
import ru.vit4liy.rsc.service.EntityService;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class SessionService extends EntityService<Session> implements SessionBusService {
    private final IdentityModule identityModule;
    private static final long ACCESS_TOKEN_TTL = 60 * 60 * 1000L;

    public SessionService(IdentityModule identityModule, EntityRepository<Session> entityRepository, PermissionService permissionService) {
        super(entityRepository, permissionService);
        this.identityModule = identityModule;
    }

    public void auth(String username, String password, String deviceName) throws Exception{
        try {
            if (username == null || password == null) {
                throw new Exception("Username or password is missing!");
            }

            User user = identityModule.getUserService().findByUsername(username)
                    .orElseThrow(() -> new Exception("Wrong username or password!"));

            if (!ServiceHash.isMatch(password, user.getPasswordHash())) {
                throw new Exception("Wrong username or password!");
                return;
            }

            ClientUserPair pair = new ClientUserPair(deviceName, username);
            SessionService sessionService = identityModule.getSessionService();

            Optional<Session> existingSession = sessionService.findByUsernameAndDevice(username, deviceName);
            Session session;

            if (existingSession.isPresent()) {
                session = existingSession.get();
            } else {
                session = sessionService.create(pair);
            }

            String accessToken = identityModule.getTokenModule().getJwtManager().getToken(
                    user,
                    new Client(deviceName),
                    ACCESS_TOKEN_TTL
            );

            ctx.json(Map.of(
                    "status", 1,
                    "user", user,
                    "access_token", accessToken,
                    "refresh_token", session.getRefreshToken(),
                    "token_type", "Bearer",
                    "expires_in", ACCESS_TOKEN_TTL / 1000
            ));
            ctx.status(200);

        } catch (ServiceExecutionException e) {
            answerErr(ctx, 403, 0, e.getMessage());
        } catch (JwtBuildException e) {
            answerErr(ctx, 500, 0, "Token generation exception: " + e.getMessage());
        }
    }






    public Session create(ClientUserPair pair) throws Exception {
        if (pair == null || pair.getUsername() == null || pair.getDevice() == null) {
            throw new Exception("Username and device cannot be empty!");
        }

        Session session = new Session();
        session.setUsername(pair.getUsername());
        session.setDevice(pair.getDevice());
        session.setRefreshToken(Application.getInstance().getTokenModule().getTokenMaster64().generate());

        return repository.(session);
    }

    public Session getOrCreate(ClientUserPair pair) {
        return repository.findByUsernameAndDevice(pair.getUsername(), pair.getDevice())
                .orElseGet(() -> {
                    try {
                        return create(pair);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });
    }

    public Optional<Session> findByRefreshToken(String refreshToken) {
        return repository.findByRefreshToken(refreshToken);
    }

    public List<Session> findByUsername(String username) {
        return repository.findByUsername(username);
    }

    public void revokeByUsernameAndDevice(String username, String device) throws Exception {
        repository.deleteByUsernameAndDevice(username, device);
    }

    public Optional<Session> findByUsernameAndDevice(String username, String device) {
        return repository.findByUsernameAndDevice(username, device);
    }

    @Override
    protected SessionRepository getRepository() {
        return repository;
    }
}
