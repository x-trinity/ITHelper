package ru.vit4liy.frontend.data.web.services.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.vit4liy.base.bus.services.LocationBusService;
import ru.vit4liy.base.model.location.Location;
import ru.vit4liy.perm.Permissible;
import java.net.http.HttpClient;
import java.util.List;
import java.util.Optional;

public class HttpLocationService extends HttpApiClient implements LocationBusService {

    public HttpLocationService(HttpClient client, String baseUrl, ObjectMapper mapper) {
        super(client, baseUrl, mapper);
    }

    @Override
    public Optional<Location> getLocationByKey(Permissible executor, String key) throws Exception {
        return getOptional("/api/location/key/" + encode(key), Location.class);
    }

    @Override
    public List<Location> searchLocationsByDisplayName(Permissible executor, String displayNamePart) throws Exception {
        return getList("/api/location/search/" + encode(displayNamePart), Location.class);
    }

    @Override
    public List<Location> getChildLocations(Permissible executor, Long parentId) throws Exception {
        if (parentId == null) {
            return getList("/api/location/children/root", Location.class);
        }
        return getList("/api/location/children/" + parentId, Location.class);
    }

    @Override
    public long create(Permissible permissible, Location location) throws Exception {
        return postForLong("/api/location", location);
    }

    @Override
    public Optional<Location> getById(Permissible permissible, long id) throws Exception {
        return getOptional("/api/location/" + id, Location.class);
    }

    @Override
    public boolean update(Permissible permissible, Location location) throws Exception {
        return putForBoolean("/api/location/" + location.getId(), location);
    }

    @Override
    public boolean delete(Permissible permissible, long id) throws Exception {
        return deleteForBoolean("/api/location/" + id);
    }

    @Override
    public List<Location> getAll(Permissible permissible) throws Exception {
        return getList("/api/location", Location.class);
    }

    private String encode(String s) {
        if (s == null) return "";
        return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
    }
}