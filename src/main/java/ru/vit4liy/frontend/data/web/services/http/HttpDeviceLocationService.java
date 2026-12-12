package ru.vit4liy.frontend.data.web.services.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.vit4liy.base.bus.services.DeviceLocationBusService;
import ru.vit4liy.base.model.intersections.DeviceLocation;
import ru.vit4liy.perm.Permissible;
import ru.vit4liy.rsc.misc.MultiId;
import java.net.http.HttpClient;
import java.util.List;
import java.util.Optional;

public class HttpDeviceLocationService extends HttpApiClient implements DeviceLocationBusService {

    public HttpDeviceLocationService(HttpClient client, String baseUrl, ObjectMapper mapper) {
        super(client, baseUrl, mapper);
    }

    @Override
    public MultiId<Long> create(Permissible permissible, DeviceLocation deviceLocation) throws Exception {
        return postForObject("/api/deviceLocation", deviceLocation, MultiId.class);
    }

    @Override
    public Optional<DeviceLocation> getById(Permissible permissible, MultiId<Long> multiId) throws Exception {
        try {
            Long id1 = multiId.getByIdx(0);
            Long id2 = multiId.getByIdx(1);
            return getOptional("/api/deviceLocation/" + id1 + "/" + id2, DeviceLocation.class);
        } catch (IndexOutOfBoundsException | NullPointerException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<DeviceLocation> findAllByIdA(Permissible permissible, long deviceId) throws Exception {
        return getList("/api/deviceLocation/byDevice/" + deviceId, DeviceLocation.class);
    }

    @Override
    public List<DeviceLocation> findAllByIdB(Permissible permissible, long locationId) throws Exception {
        return getList("/api/deviceLocation/byLocation/" + locationId, DeviceLocation.class);
    }

    @Override
    public boolean update(Permissible permissible, DeviceLocation deviceLocation) throws Exception {
        return putForBoolean("/api/deviceLocation", deviceLocation);
    }

    @Override
    public boolean delete(Permissible permissible, MultiId<Long> multiId) throws Exception {
        try {
            Long id1 = multiId.getByIdx(0);
            Long id2 = multiId.getByIdx(1);
            return deleteForBoolean("/api/deviceLocation/" + id1 + "/" + id2);
        } catch (IndexOutOfBoundsException | NullPointerException e) {
            return false;
        }
    }

    @Override
    public List<DeviceLocation> getAll(Permissible permissible) throws Exception {
        return getList("/api/deviceLocation", DeviceLocation.class);
    }
}