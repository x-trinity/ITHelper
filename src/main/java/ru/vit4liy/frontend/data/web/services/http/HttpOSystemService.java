package ru.vit4liy.frontend.data.web.services.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.vit4liy.base.bus.services.OSystemBusService;
import ru.vit4liy.base.model.device.system.OSystem;
import ru.vit4liy.perm.Permissible;
import java.net.http.HttpClient;
import java.util.List;
import java.util.Optional;

public class HttpOSystemService extends HttpApiClient implements OSystemBusService {

    public HttpOSystemService(HttpClient client, String baseUrl, ObjectMapper mapper) {
        super(client, baseUrl, mapper);
    }

    @Override
    public long create(Permissible permissible, OSystem oSystem) throws Exception {
        return postForLong("/api/os", oSystem);
    }

    @Override
    public Optional<OSystem> getById(Permissible permissible, long id) throws Exception {
        return getOptional("/api/os/" + id, OSystem.class);
    }

    @Override
    public boolean update(Permissible permissible, OSystem oSystem) throws Exception {
        return putForBoolean("/api/os/" + oSystem.getId(), oSystem);
    }

    @Override
    public boolean delete(Permissible permissible, long id) throws Exception {
        return deleteForBoolean("/api/os/" + id);
    }

    @Override
    public List<OSystem> getAll(Permissible permissible) throws Exception {
        return getList("/api/os", OSystem.class);
    }
}