package ru.vit4liy.frontend.data.web.services.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.vit4liy.base.bus.services.UserBusService;
import ru.vit4liy.base.model.user.User;
import ru.vit4liy.perm.Permissible;
import java.net.http.HttpClient;
import java.util.List;
import java.util.Optional;

public class HttpUserService extends HttpApiClient implements UserBusService {
    public HttpUserService(HttpClient client, String baseUrl, ObjectMapper mapper) {
        super(client, baseUrl, mapper);
    }

    @Override
    public User register(Permissible permissible, String username, String password, String roleKey) throws Exception {
        User u = new User();
        u.setUsername(username);
        u.setPlainPassword(password);
        u.setRole(roleKey != null ? roleKey : "default");
        long id = postForLong("/api/user", u);
        u.setId(id);
        return u;
    }

    @Override
    public User registerAdmin(String password) throws Exception {
        return register(null, "admin", password, "admin");
    }

    @Override
    public Optional<User> findByUsername(Permissible permissible, String username) throws Exception {
        return getOptional("/api/user/username/" + encode(username), User.class);
    }

    @Override
    public long create(Permissible permissible, User user) throws Exception {
        return postForLong("/api/user", user);
    }

    @Override
    public Optional<User> getById(Permissible permissible, long id) throws Exception {
        return getOptional("/api/user/" + id, User.class);
    }

    @Override
    public boolean update(Permissible permissible, User user) throws Exception {
        return putForBoolean("/api/user/" + user.getId(), user);
    }

    @Override
    public boolean delete(Permissible permissible, long id) throws Exception {
        return deleteForBoolean("/api/user/" + id);
    }

    @Override
    public List<User> getAll(Permissible permissible) throws Exception {
        return getList("/api/user", User.class);
    }

    private String encode(String s) {
        if (s == null) return "";
        return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
    }
}