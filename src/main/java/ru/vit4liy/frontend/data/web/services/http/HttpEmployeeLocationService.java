package ru.vit4liy.frontend.data.web.services.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.vit4liy.base.bus.services.EmployeeLocationBusService;
import ru.vit4liy.base.model.intersections.EmployeeLocation;
import ru.vit4liy.perm.Permissible;
import ru.vit4liy.rsc.misc.MultiId;
import java.net.http.HttpClient;
import java.util.List;
import java.util.Optional;

public class HttpEmployeeLocationService extends HttpApiClient implements EmployeeLocationBusService {

    public HttpEmployeeLocationService(HttpClient client, String baseUrl, ObjectMapper mapper) {
        super(client, baseUrl, mapper);
    }

    @Override
    public MultiId<Long> create(Permissible permissible, EmployeeLocation employeeLocation) throws Exception {
        return postForObject("/api/employeeLocation", employeeLocation, MultiId.class);
    }

    @Override
    public Optional<EmployeeLocation> getById(Permissible permissible, MultiId<Long> multiId) throws Exception {
        try {
            Long id1 = multiId.getByIdx(0);
            Long id2 = multiId.getByIdx(1);
            return getOptional("/api/employeeLocation/" + id1 + "/" + id2, EmployeeLocation.class);
        } catch (IndexOutOfBoundsException | NullPointerException e) {
            return Optional.empty();
        }
    }

    @Override
    public List<EmployeeLocation> findAllByIdA(Permissible permissible, long employeeId) throws Exception {
        return getList("/api/employeeLocation/byEmployee/" + employeeId, EmployeeLocation.class);
    }

    @Override
    public List<EmployeeLocation> findAllByIdB(Permissible permissible, long locationId) throws Exception {
        return getList("/api/employeeLocation/byLocation/" + locationId, EmployeeLocation.class);
    }

    @Override
    public boolean update(Permissible permissible, EmployeeLocation employeeLocation) throws Exception {
        return putForBoolean("/api/employeeLocation", employeeLocation);
    }

    @Override
    public boolean delete(Permissible permissible, MultiId<Long> multiId) throws Exception {
        try {
            Long id1 = multiId.getByIdx(0);
            Long id2 = multiId.getByIdx(1);
            return deleteForBoolean("/api/employeeLocation/" + id1 + "/" + id2);
        } catch (IndexOutOfBoundsException | NullPointerException e) {
            return false;
        }
    }

    @Override
    public List<EmployeeLocation> getAll(Permissible permissible) throws Exception {
        return getList("/api/employeeLocation", EmployeeLocation.class);
    }
}