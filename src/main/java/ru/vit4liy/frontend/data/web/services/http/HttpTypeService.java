package ru.vit4liy.frontend.data.web.services.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.vit4liy.base.bus.services.TypeBusService;
import ru.vit4liy.base.model.type.Type;
import ru.vit4liy.perm.Permissible;
import java.net.http.HttpClient;
import java.util.List;
import java.util.Optional;

public class HttpTypeService extends HttpApiClient implements TypeBusService {

    public HttpTypeService(HttpClient client, String baseUrl, ObjectMapper mapper) {
        super(client, baseUrl, mapper);
    }

    @Override
    public Optional<Type> getTypeByDisplayName(Permissible executor, String displayName) throws Exception {
        return getOptional("/api/type/name/" + encode(displayName), Type.class);
    }

    @Override
    public long create(Permissible permissible, Type type) throws Exception {
        return postForLong("/api/type", type);
    }

    @Override
    public Optional<Type> getById(Permissible permissible, long id) throws Exception {
        return getOptional("/api/type/" + id, Type.class);
    }

    @Override
    public boolean update(Permissible permissible, Type type) throws Exception {
        return putForBoolean("/api/type/" + type.getId(), type);
    }

    @Override
    public boolean delete(Permissible permissible, long id) throws Exception {
        return deleteForBoolean("/api/type/" + id);
    }

    @Override
    public List<Type> getAll(Permissible permissible) throws Exception {
        return getList("/api/type", Type.class);
    }

    private String encode(String s) {
        if (s == null) return "";
        return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
    }
}