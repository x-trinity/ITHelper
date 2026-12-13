package ru.vit4liy.backend.modules.web;

import io.javalin.Javalin;
import ru.vit4liy.backend.modules.BackendModuleLoader;
import ru.vit4liy.backend.modules.identity.IdentityModule;
import ru.vit4liy.backend.modules.web.controllers.*;
import ru.vit4liy.base.util.Log;
import ru.vit4liy.modular.Module;
import ru.vit4liy.modular.ModuleLoader;
import ru.vit4liy.modular.exception.ModuleInitializeException;
import ru.vit4liy.modular.exception.ModuleShutdownException;

import java.util.Set;

public class WebModule extends Module {
    private Javalin app;
    private int webPort;
    private DeviceController deviceController;
    private EmployeeController employeeController;
    private LocationController locationController;
    private OSystemController oSystemController;
    private PhoneController phoneController;
    private TypeController typeController;
    private TypeMarkController typeMarkController;
    private DeviceLocationController deviceLocationController;
    private EmployeeLocationController employeeLocationController;
    private LocationPhonesController locationPhonesController;
    private DatabaseController databaseController;
    private AuthController authController;
    private UserController userController;
    private SessionController sessionController;

    public WebModule(ModuleLoader loader) {
        super(loader);
    }

    @Override
    public void initialize() throws ModuleInitializeException {
        BackendModuleLoader bml = (BackendModuleLoader) loader;
        this.webPort = bml.getConfig().getInt("web.port", 2301);
        Log.out("Starting backend web application on port " + webPort + "...");
        IdentityModule identityModule;
        try {
            identityModule = loader.getModule(IdentityModule.class);
        } catch (ClassNotFoundException e) {
            throw new ModuleInitializeException("IdentityModule not found!");
        }
        this.app = Javalin.create();
        this.app.before(new JwtAuthMiddleware(identityModule));
        this.app.after(ctx -> CurrentUserHolder.clear());
        this.app.start("0.0.0.0", webPort);
        Log.out("Backend web application started successfully!");
        Log.out("Starting web controllers");
        this.deviceController = new DeviceController(app);
        this.employeeController = new EmployeeController(app);
        this.locationController = new LocationController(app);
        this.oSystemController = new OSystemController(app);
        this.phoneController = new PhoneController(app);
        this.typeController = new TypeController(app);
        this.typeMarkController = new TypeMarkController(app);
        this.deviceLocationController = new DeviceLocationController(app);
        this.employeeLocationController = new EmployeeLocationController(app);
        this.locationPhonesController = new LocationPhonesController(app);
        this.databaseController = new DatabaseController(app);
        this.authController = new AuthController(app, identityModule);
        this.userController = new UserController(app);
        this.sessionController = new SessionController(app);
        Log.out("All controllers has been started successfully!");
    }

    @Override
    public void shutdown() throws ModuleShutdownException {
        if (this.app != null) {
            this.app.stop();
        }
    }

    @Override
    public String moduleName() {
        return "Web";
    }

    @Override
    protected Set<Class<? extends Module>> dependencies() {
        return Set.of(IdentityModule.class);
    }

    public DeviceController getDeviceController() { return deviceController; }
    public EmployeeController getEmployeeController() { return employeeController; }
    public LocationController getLocationController() { return locationController; }
    public OSystemController getoSystemController() { return oSystemController; }
    public PhoneController getPhoneController() { return phoneController; }
    public TypeController getTypeController() { return typeController; }
    public TypeMarkController getTypeMarkController() { return typeMarkController; }
    public DeviceLocationController getDeviceLocationController() { return deviceLocationController; }
    public EmployeeLocationController getEmployeeLocationController() { return employeeLocationController; }
    public LocationPhonesController getLocationPhonesController() { return locationPhonesController; }
    public DatabaseController getDatabaseController() { return databaseController; }
    public AuthController getAuthController() { return authController; }
    public UserController getUserController() { return userController; }
    public SessionController getSessionController() { return sessionController; }
}