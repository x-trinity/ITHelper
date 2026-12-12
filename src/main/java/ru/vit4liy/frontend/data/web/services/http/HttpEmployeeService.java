package ru.vit4liy.frontend.data.web.services.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.vit4liy.base.bus.services.EmployeeBusService;
import ru.vit4liy.base.model.employee.Employee;
import ru.vit4liy.perm.Permissible;
import java.net.http.HttpClient;
import java.util.List;
import java.util.Optional;

public class HttpEmployeeService extends HttpApiClient implements EmployeeBusService {

    public HttpEmployeeService(HttpClient client, String baseUrl, ObjectMapper mapper) {
        super(client, baseUrl, mapper);
    }

    @Override
    public List<Employee> getEmployeesByStatus(Permissible executor, int status) throws Exception {
        return getList("/api/employee/status/" + status, Employee.class);
    }

    @Override
    public List<Employee> searchEmployeesBySurname(Permissible executor, String surnamePart) throws Exception {
        return getList("/api/employee/search/surname/" + encode(surnamePart), Employee.class);
    }

    @Override
    public List<Employee> searchEmployeesByName(Permissible executor, String namePart) throws Exception {
        return getList("/api/employee/search/name/" + encode(namePart), Employee.class);
    }

    @Override
    public List<Employee> searchEmployeesByFullName(Permissible executor, String query) throws Exception {
        return getList("/api/employee/search/full/" + encode(query), Employee.class);
    }

    @Override
    public long create(Permissible permissible, Employee employee) throws Exception {
        return postForLong("/api/employee", employee);
    }

    @Override
    public Optional<Employee> getById(Permissible permissible, long id) throws Exception {
        return getOptional("/api/employee/" + id, Employee.class);
    }

    @Override
    public boolean update(Permissible permissible, Employee employee) throws Exception {
        return putForBoolean("/api/employee/" + employee.getId(), employee);
    }

    @Override
    public boolean delete(Permissible permissible, long id) throws Exception {
        return deleteForBoolean("/api/employee/" + id);
    }

    @Override
    public List<Employee> getAll(Permissible permissible) throws Exception {
        return getList("/api/employee", Employee.class);
    }

    private String encode(String s) {
        if (s == null) return "";
        return java.net.URLEncoder.encode(s, java.nio.charset.StandardCharsets.UTF_8);
    }
}