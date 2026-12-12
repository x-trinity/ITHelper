package ru.vit4liy.frontend.data.web.services.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.vit4liy.base.bus.services.DeviceBusService;
import ru.vit4liy.base.model.device.Device;
import ru.vit4liy.perm.Permissible;
import java.net.http.HttpClient;
import java.util.List;
import java.util.Optional;

public class HttpDeviceService extends HttpApiClient implements DeviceBusService {

    public HttpDeviceService(HttpClient client, String baseUrl, ObjectMapper mapper) {
        super(client, baseUrl, mapper);
    }

    @Override
    public Optional<Device> getDeviceBySerial(Permissible executor, String serial) throws Exception {
        return getOptional("/api/device/serial/" + encode(serial), Device.class);
    }

    @Override
    public Optional<Device> getDeviceByInventory(Permissible executor, String inventory) throws Exception {
        return getOptional("/api/device/inventory/" + encode(inventory), Device.class);
    }

    @Override
    public List<Device> getDevicesByTypeId(Permissible executor, long typeId) throws Exception {
        return getList("/api/device/type/" + typeId, Device.class);
    }

    @Override
    public List<Device> getDevicesByStatus(Permissible executor, String status) throws Exception {
        return getList("/api/device/status/" + encode(status), Device.class);
    }

    @Override
    public List<Device> getDevicesByIp(Permissible executor, String ip) throws Exception {
        return getList("/api/device/ip/" + encode(ip), Device.class);
    }

    @Override
    public List<Device> getDevicesByOsId(Permissible executor, long osId) throws Exception {
        return getList("/api/device/os/" + osId, Device.class);
    }

    @Override
    public long create(Permissible permissible, Device device) throws Exception {
        return postForLong("/api/device", device);
    }

    @Override
    public Optional<Device> getById(Permissible permissible, long id) throws Exception {
        return getOptional("/api/device/" + id, Device.class);
    }

    @Override
    public boolean update(Permissible permissible, Device device) throws Exception {
        return putForBoolean("/api/device/" + device.getId(), device);
    }

    @Override
    public boolean delete(Permissible permissible, long id) throws Exception {
        return deleteForBoolean("/api/device/" + id);
    }

    @Override
    public List<Device> getAll(Permissible permissible) throws Exception {
        return getList("/api/device", Device.class);
    }

    private String encode(String s) {
        if (s == null) return "";
        return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
    }
}