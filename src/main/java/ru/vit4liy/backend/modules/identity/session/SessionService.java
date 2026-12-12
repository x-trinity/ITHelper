package ru.vit4liy.backend.modules.identity.session;

import ru.vit4liy.backend.modules.identity.IdentityModule;
import ru.vit4liy.base.ServiceHash;
import ru.vit4liy.base.bus.services.SessionBusService;
import ru.vit4liy.base.model.session.Session;
import ru.vit4liy.base.model.user.Client;
import ru.vit4liy.base.model.user.ClientUserPair;
import ru.vit4liy.base.model.user.User;
import ru.vit4liy.perm.MissingPermissionException;
import ru.vit4liy.perm.Permissible;
import ru.vit4liy.perm.PermissionService;
import ru.vit4liy.rsc.repository.EntityRepository;
import ru.vit4liy.rsc.service.EntityService;
import x.trinity.jwt.JwtBuildException;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class SessionService extends EntityService<Session> implements SessionBusService {
    private final IdentityModule identityModule;
    private static final long ACCESS_TOKEN_TTL = 60 * 60 * 1000L;
    private static final String JWT_SECRET = "INVC-SESSION-SECRET-2026";

    private final SessionRepository sessionRepository;

    public SessionService(IdentityModule identityModule, EntityRepository<Session> entityRepository,
                          PermissionService permissionService) {
        super(entityRepository, permissionService);
        this.sessionRepository = (SessionRepository) entityRepository;
        this.identityModule = identityModule;
    }

    @Override
    public long create(Permissible executor, Session entity) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "session.create");
        return super.create(executor, entity);
    }

    @Override
    public Optional<Session> getById(Permissible executor, long id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "session.read");
        return super.getById(executor, id);
    }

    @Override
    public boolean update(Permissible executor, Session entity) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "session.update");
        return super.update(executor, entity);
    }

    @Override
    public boolean delete(Permissible executor, long id) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "session.delete");
        return super.delete(executor, id);
    }

    @Override
    public List<Session> getAll(Permissible executor) throws SQLException, MissingPermissionException {
        requirePermissions(executor, "session.read");
        return super.getAll(executor);
    }

    @Override
    public List<Session> findByUsername(Permissible executor, String username) throws Exception {
        requirePermissions(executor, "session.read");
        return sessionRepository.findByUsername(username);
    }

    @Override
    public Optional<Session> findByRefreshToken(String refreshToken) throws SQLException {
        return sessionRepository.findByRefreshToken(refreshToken);
    }

    @Override
    public Optional<Session> findByUsernameAndDevice(String username, String device) throws SQLException {
        return sessionRepository.findByUsernameAndDevice(username, device);
    }

    @Override
    public void revokeByUsernameAndDevice(String username, String device) throws SQLException {
        sessionRepository.deleteByUsernameAndDevice(username, device);
    }

    @Override
    public void updateSession(Session session) throws SQLException {
        sessionRepository.update(session);
    }

    public Session authenticate(String username, String password, String deviceName) throws Exception {
        if (username == null || password == null) {
            throw new Exception("Username or password is missing!");
        }
        User user = identityModule.getUserService().findByUsernameInternal(username)
                .orElseThrow(() -> new Exception("Wrong username or password!"));
        if (!ServiceHash.isMatch(password, user.getPasswordHash())) {
            throw new Exception("Wrong username or password!");
        }
        ClientUserPair pair = new ClientUserPair(deviceName, username);
        Optional<Session> existingSession = findByUsernameAndDevice(username, deviceName);
        Session session;
        if (existingSession.isPresent()) {
            session = existingSession.get();
            session.setRefreshToken(identityModule.getTokenModule().getTokenMaster64().generate());
            repository.update(session);
        } else {
            session = create(pair);
        }
        return session;
    }

    public String generateAccessToken(User user, Client client) throws JwtBuildException {
        return identityModule.getTokenModule()
                .getJwtManager()
                .getToken(user, client, JWT_SECRET, ACCESS_TOKEN_TTL);
    }

    public Session create(ClientUserPair pair) throws Exception {
        if (pair == null || pair.getUsername() == null || pair.getDevice() == null) {
            throw new Exception("Username and device cannot be empty!");
        }
        Session session = new Session();
        session.setUsername(pair.getUsername());
        session.setDevice(pair.getDevice());
        session.setRefreshToken(identityModule.getTokenModule().getTokenMaster64().generate());
        long id = sessionRepository.create(session);
        session.setId(id);
        return session;
    }

    public Session getOrCreate(ClientUserPair pair) throws Exception {
        Optional<Session> existing = findByUsernameAndDevice(pair.getUsername(), pair.getDevice());
        return existing.orElseGet(() -> {
            try {
                return create(pair);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }
}