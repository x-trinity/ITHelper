package ru.vit4liy.frontend.data.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.vit4liy.App;
import ru.vit4liy.base.bus.BackendDataBus;
import ru.vit4liy.base.bus.services.*;
import ru.vit4liy.frontend.data.web.services.http.*;
import ru.vit4liy.rsc.entity.Entity;
import ru.vit4liy.rsc.service.GenericDatabaseBusService;
import java.net.http.HttpClient;

public class WebBackendDataBus implements BackendDataBus {
    private String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper mapper;
    private final DeviceBusService deviceBusService;
    private final DeviceLocationBusService deviceLocationBusService;
    private final EmployeeBusService employeeBusService;
    private final EmployeeLocationBusService employeeLocationBusService;
    private final LocationBusService locationBusService;
    private final LocationPhoneBusService locationPhoneBusService;
    private final OSystemBusService oSystemBusService;
    private final PhoneBusService phoneBusService;
    private final TypeBusService typeBusService;
    private final TypeMarkBusService typeMarkBusService;
    private final DatabaseService databaseService;
    private final UserBusService userBusService;
    private final SessionBusService sessionBusService;

    public WebBackendDataBus(String address, int port) {
        this.baseUrl = "http://" + address + ":" + port;
        this.httpClient = HttpClient.newHttpClient();
        this.mapper = App.getObjectMapper();
        this.deviceBusService = new HttpDeviceService(httpClient, baseUrl, mapper);
        this.deviceLocationBusService = new HttpDeviceLocationService(httpClient, baseUrl, mapper);
        this.employeeBusService = new HttpEmployeeService(httpClient, baseUrl, mapper);
        this.employeeLocationBusService = new HttpEmployeeLocationService(httpClient, baseUrl, mapper);
        this.locationBusService = new HttpLocationService(httpClient, baseUrl, mapper);
        this.locationPhoneBusService = new HttpLocationPhoneService(httpClient, baseUrl, mapper);
        this.oSystemBusService = new HttpOSystemService(httpClient, baseUrl, mapper);
        this.phoneBusService = new HttpPhoneService(httpClient, baseUrl, mapper);
        this.typeBusService = new HttpTypeService(httpClient, baseUrl, mapper);
        this.typeMarkBusService = new HttpTypeMarkService(httpClient, baseUrl, mapper);
        this.databaseService = new HttpDatabaseService(httpClient, baseUrl, mapper);
        this.userBusService = new HttpUserService(httpClient, baseUrl, mapper);
        this.sessionBusService = new HttpSessionService(httpClient, baseUrl, mapper);
    }

    @Override
    public void updateBaseUrl(String address, int port) {
        this.baseUrl = "http://" + address + ":" + port;
        ((HttpDeviceService) deviceBusService).setBaseUrl(this.baseUrl);
        ((HttpDeviceLocationService) deviceLocationBusService).setBaseUrl(this.baseUrl);
        ((HttpEmployeeService) employeeBusService).setBaseUrl(this.baseUrl);
        ((HttpEmployeeLocationService) employeeLocationBusService).setBaseUrl(this.baseUrl);
        ((HttpLocationService) locationBusService).setBaseUrl(this.baseUrl);
        ((HttpLocationPhoneService) locationPhoneBusService).setBaseUrl(this.baseUrl);
        ((HttpOSystemService) oSystemBusService).setBaseUrl(this.baseUrl);
        ((HttpPhoneService) phoneBusService).setBaseUrl(this.baseUrl);
        ((HttpTypeService) typeBusService).setBaseUrl(this.baseUrl);
        ((HttpTypeMarkService) typeMarkBusService).setBaseUrl(this.baseUrl);
        ((HttpDatabaseService) databaseService).setBaseUrl(this.baseUrl);
        ((HttpUserService) userBusService).setBaseUrl(this.baseUrl);
        ((HttpSessionService) sessionBusService).setBaseUrl(this.baseUrl);
    }

    @Override public DeviceBusService getDeviceService() { return deviceBusService; }
    @Override public DeviceLocationBusService getDeviceLocationService() { return deviceLocationBusService; }
    @Override public EmployeeBusService getEmployeeService() { return employeeBusService; }
    @Override public EmployeeLocationBusService getEmployeeLocationService() { return employeeLocationBusService; }
    @Override public LocationBusService getLocationService() { return locationBusService; }
    @Override public LocationPhoneBusService getLocationPhoneService() { return locationPhoneBusService; }
    @Override public OSystemBusService getOSystemService() { return oSystemBusService; }
    @Override public PhoneBusService getPhoneService() { return phoneBusService; }
    @Override public TypeBusService getTypeService() { return typeBusService; }
    @Override public TypeMarkBusService getTypeMarkService() { return typeMarkBusService; }
    @Override public DatabaseService getDatabaseService() { return databaseService; }
    @Override public UserBusService getUserService() { return userBusService; }
    @Override public SessionBusService getSessionService() { return sessionBusService; }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends Entity> GenericDatabaseBusService<T> getService(Class<?> clazz) {
        if (clazz == ru.vit4liy.base.model.device.Device.class) return (GenericDatabaseBusService<T>) deviceBusService;
        else if (clazz == ru.vit4liy.base.model.location.Location.class) return (GenericDatabaseBusService<T>) locationBusService;
        else if (clazz == ru.vit4liy.base.model.type.Type.class) return (GenericDatabaseBusService<T>) typeBusService;
        else if (clazz == ru.vit4liy.base.model.typemark.TypeMark.class) return (GenericDatabaseBusService<T>) typeMarkBusService;
        else if (clazz == ru.vit4liy.base.model.device.system.OSystem.class) return (GenericDatabaseBusService<T>) oSystemBusService;
        else if (clazz == ru.vit4liy.base.model.employee.Employee.class) return (GenericDatabaseBusService<T>) employeeBusService;
        else if (clazz == ru.vit4liy.base.model.phone.Phone.class) return (GenericDatabaseBusService<T>) phoneBusService;
        else if (clazz == ru.vit4liy.base.model.intersections.DeviceLocation.class) return (GenericDatabaseBusService<T>) deviceLocationBusService;
        else if (clazz == ru.vit4liy.base.model.intersections.EmployeeLocation.class) return (GenericDatabaseBusService<T>) employeeLocationBusService;
        else if (clazz == ru.vit4liy.base.model.intersections.LocationPhone.class) return (GenericDatabaseBusService<T>) locationPhoneBusService;
        throw new IllegalArgumentException("Unknown or unsupported class: " + clazz.getName());
    }
}