package ru.vit4liy.frontend.data.web.services.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.vit4liy.base.bus.services.PhoneBusService;
import ru.vit4liy.base.model.phone.Phone;
import ru.vit4liy.perm.Permissible;
import java.net.http.HttpClient;
import java.util.List;
import java.util.Optional;

public class HttpPhoneService extends HttpApiClient implements PhoneBusService {

    public HttpPhoneService(HttpClient client, String baseUrl, ObjectMapper mapper) {
        super(client, baseUrl, mapper);
    }

    @Override
    public Optional<Phone> getPhoneByCorpNumber(Permissible executor, String corpNumber) throws Exception {
        return getOptional("/api/phone/corp/" + encode(corpNumber), Phone.class);
    }

    @Override
    public Optional<Phone> getPhoneByPublicNumber(Permissible executor, String publicNumber) throws Exception {
        return getOptional("/api/phone/public/" + encode(publicNumber), Phone.class);
    }

    @Override
    public List<Phone> getPhonesByIp(Permissible executor, String ip) throws Exception {
        return getList("/api/phone/ip/" + encode(ip), Phone.class);
    }

    @Override
    public long create(Permissible permissible, Phone phone) throws Exception {
        return postForLong("/api/phone", phone);
    }

    @Override
    public Optional<Phone> getById(Permissible permissible, long id) throws Exception {
        return getOptional("/api/phone/" + id, Phone.class);
    }

    @Override
    public boolean update(Permissible permissible, Phone phone) throws Exception {
        return putForBoolean("/api/phone/" + phone.getId(), phone);
    }

    @Override
    public boolean delete(Permissible permissible, long id) throws Exception {
        return deleteForBoolean("/api/phone/" + id);
    }

    @Override
    public List<Phone> getAll(Permissible permissible) throws Exception {
        return getList("/api/phone", Phone.class);
    }

    private String encode(String s) {
        if (s == null) return "";
        return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
    }
}