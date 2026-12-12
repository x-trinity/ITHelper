package ru.vit4liy.frontend.data.web.services.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.vit4liy.base.bus.services.LocationPhoneBusService;
import ru.vit4liy.base.model.intersections.LocationPhone;
import ru.vit4liy.perm.Permissible;
import ru.vit4liy.rsc.misc.MultiId;
import java.net.http.HttpClient;
import java.util.List;
import java.util.Optional;

public class HttpLocationPhoneService extends HttpApiClient implements LocationPhoneBusService {

    public HttpLocationPhoneService(HttpClient client, String baseUrl, ObjectMapper mapper) {
        super(client, baseUrl, mapper);
    }

    @Override
    public MultiId<Long> create(Permissible permissible, LocationPhone locationPhone) throws Exception {
        return postForObject("/api/locationPhone", locationPhone, MultiId.class);
    }

    @Override
    public Optional<LocationPhone> getById(Permissible permissible, MultiId<Long> multiId) throws Exception {
        try {
            Long id1 = multiId.getByIdx(0);
            Long id2 = multiId.getByIdx(1);
            return getOptional("/api/locationPhone/" + id1 + "/" + id2, LocationPhone.class);
        } catch (IndexOutOfBoundsException | NullPointerException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<LocationPhone> findAllByIdA(Permissible permissible, long locationId) throws Exception {
        return getList("/api/locationPhone/byLocation/" + locationId, LocationPhone.class);
    }

    @Override
    public List<LocationPhone> findAllByIdB(Permissible permissible, long phoneId) throws Exception {
        return getList("/api/locationPhone/byPhone/" + phoneId, LocationPhone.class);
    }

    @Override
    public boolean update(Permissible permissible, LocationPhone locationPhone) throws Exception {
        return putForBoolean("/api/locationPhone", locationPhone);
    }

    @Override
    public boolean delete(Permissible permissible, MultiId<Long> multiId) throws Exception {
        try {
            Long id1 = multiId.getByIdx(0);
            Long id2 = multiId.getByIdx(1);
            return deleteForBoolean("/api/locationPhone/" + id1 + "/" + id2);
        } catch (IndexOutOfBoundsException | NullPointerException e) {
            return false;
        }
    }

    @Override
    public List<LocationPhone> getAll(Permissible permissible) throws Exception {
        return getList("/api/locationPhone", LocationPhone.class);
    }
}