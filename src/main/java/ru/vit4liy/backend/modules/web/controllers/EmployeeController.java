package ru.vit4liy.backend.modules.web.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;
import ru.vit4liy.base.model.employee.Employee;

public class EmployeeController extends ApiController {

    public EmployeeController(Javalin app) {
        super(app);
    }

    @Override
    protected void initEndpoints() {
        get("", this::getAll);
        get("/{id}", this::getById);
        get("/status/{status}", this::getByStatus);
        get("/search/surname/{part}", this::searchBySurname);
        get("/search/name/{part}", this::searchByName);
        get("/search/full/{query}", this::searchByFullName);
        post("", this::create);
        put("/{id}", this::update);
        delete("/{id}", this::delete);
    }

    @Override
    protected String path() {
        return "api/employee";
    }

    private void getAll(Context ctx) {
        try {
            sendOk(ctx, bus().getEmployeeService().getAll(executor()));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getById(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            bus().getEmployeeService().getById(executor(), id).ifPresentOrElse(
                    e -> sendOk(ctx, e),
                    () -> sendError(ctx, "Employee not found")
            );
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getByStatus(Context ctx) {
        try {
            int status = parseIntParam(ctx, "status");
            sendOk(ctx, bus().getEmployeeService().getEmployeesByStatus(executor(), status));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void searchBySurname(Context ctx) {
        try {
            String part = ctx.pathParam("part");
            sendOk(ctx, bus().getEmployeeService().searchEmployeesBySurname(executor(), part));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void searchByName(Context ctx) {
        try {
            String part = ctx.pathParam("part");
            sendOk(ctx, bus().getEmployeeService().searchEmployeesByName(executor(), part));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void searchByFullName(Context ctx) {
        try {
            String query = ctx.pathParam("query");
            sendOk(ctx, bus().getEmployeeService().searchEmployeesByFullName(executor(), query));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void create(Context ctx) {
        try {
            Employee emp = ctx.bodyAsClass(Employee.class);
            long id = bus().getEmployeeService().create(executor(), emp);
            sendOk(ctx, id);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void update(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            Employee emp = ctx.bodyAsClass(Employee.class);
            emp.setId(id);
            boolean ok = bus().getEmployeeService().update(executor(), emp);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void delete(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            boolean ok = bus().getEmployeeService().delete(executor(), id);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }
}