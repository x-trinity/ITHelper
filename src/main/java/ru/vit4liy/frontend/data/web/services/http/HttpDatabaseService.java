package ru.vit4liy.frontend.data.web.services.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.vit4liy.base.bus.services.DatabaseService;
import ru.vit4liy.perm.Permissible;
import java.net.http.HttpClient;

public class HttpDatabaseService extends HttpApiClient implements DatabaseService {

    public HttpDatabaseService(HttpClient client, String baseUrl, ObjectMapper mapper) {
        super(client, baseUrl, mapper);
    }

    @Override
    public void removeAll(Permissible executor) throws Exception {
        deleteForBoolean("/api/database/removeAll");
    }
}