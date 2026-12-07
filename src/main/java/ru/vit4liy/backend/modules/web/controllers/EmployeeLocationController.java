package ru.vit4liy.backend.modules.web.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;
import ru.vit4liy.web.Controller;

public class EmployeeLocationController extends Controller {
    public EmployeeLocationController(Javalin app) {
        super(app);
    }

    @Override
    protected void initEndpoints() {
        post("", this::createResource);
        get("", this::readResource);
        put("", this::updateResource);
        delete("", this::deleteResource);
    }

    private void createResource(Context context) throws Exception{

    }

    private void readResource(Context context) throws Exception{

    }

    private void updateResource(Context context) throws Exception{

    }

    private void deleteResource(Context context) throws Exception{

    }

    @Override
    protected String path() {
        return "model/employeeLocation";
    }
}
