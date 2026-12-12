package ru.vit4liy.frontend.data.web.services.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.vit4liy.base.bus.services.TypeMarkBusService;
import ru.vit4liy.base.model.typemark.TypeMark;
import ru.vit4liy.perm.Permissible;
import java.net.http.HttpClient;
import java.util.List;
import java.util.Optional;

public class HttpTypeMarkService extends HttpApiClient implements TypeMarkBusService {

    public HttpTypeMarkService(HttpClient client, String baseUrl, ObjectMapper mapper) {
        super(client, baseUrl, mapper);
    }

    @Override
    public List<TypeMark> getTypeMarksByTypeId(Permissible executor, long typeId) throws Exception {
        return getList("/api/typemark/type/" + typeId, TypeMark.class);
    }

    @Override
    public Optional<TypeMark> getTypeMarkByDisplayName(Permissible executor, String displayName) throws Exception {
        return getOptional("/api/typemark/name/" + encode(displayName), TypeMark.class);
    }

    @Override
    public long create(Permissible permissible, TypeMark typeMark) throws Exception {
        return postForLong("/api/typemark", typeMark);
    }

    @Override
    public Optional<TypeMark> getById(Permissible permissible, long id) throws Exception {
        return getOptional("/api/typemark/" + id, TypeMark.class);
    }

    @Override
    public boolean update(Permissible permissible, TypeMark typeMark) throws Exception {
        return putForBoolean("/api/typemark/" + typeMark.getId(), typeMark);
    }

    @Override
    public boolean delete(Permissible permissible, long id) throws Exception {
        return deleteForBoolean("/api/typemark/" + id);
    }

    @Override
    public List<TypeMark> getAll(Permissible permissible) throws Exception {
        return getList("/api/typemark", TypeMark.class);
    }

    private String encode(String s) {
        if (s == null) return "";
        return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
    }
}