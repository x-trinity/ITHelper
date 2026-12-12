package ru.vit4liy.frontend.data.web.services.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.vit4liy.base.bus.services.SessionBusService;
import ru.vit4liy.base.model.session.Session;
import ru.vit4liy.perm.Permissible;
import java.net.http.HttpClient;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class HttpSessionService extends HttpApiClient implements SessionBusService {
    public HttpSessionService(HttpClient client, String baseUrl, ObjectMapper mapper) {
        super(client, baseUrl, mapper);
    }

    @Override
    public List<Session> findByUsername(Permissible executor, String username) throws Exception {
        return getList("/api/session/byUser/" + encode(username), Session.class);
    }

    @Override
    public Optional<Session> findByRefreshToken(String refreshToken) throws SQLException {
        throw new UnsupportedOperationException("Not available via HTTP");
    }

    @Override
    public Optional<Session> findByUsernameAndDevice(String username, String device) throws SQLException {
        throw new UnsupportedOperationException("Not available via HTTP");
    }

    @Override
    public void revokeByUsernameAndDevice(String username, String device) throws SQLException {
        throw new UnsupportedOperationException("Not available via HTTP");
    }

    @Override
    public void updateSession(Session session) throws SQLException {
        throw new UnsupportedOperationException("Not available via HTTP");
    }

    @Override
    public long create(Permissible permissible, Session session) throws Exception {
        return postForLong("/api/session", session);
    }

    @Override
    public Optional<Session> getById(Permissible permissible, long id) throws Exception {
        return getOptional("/api/session/" + id, Session.class);
    }

    @Override
    public boolean update(Permissible permissible, Session session) throws Exception {
        return putForBoolean("/api/session/" + session.getId(), session);
    }

    @Override
    public boolean delete(Permissible permissible, long id) throws Exception {
        return deleteForBoolean("/api/session/" + id);
    }

    @Override
    public List<Session> getAll(Permissible permissible) throws Exception {
        return getList("/api/session", Session.class);
    }

    private String encode(String s) {
        if (s == null) return "";
        return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
    }
}