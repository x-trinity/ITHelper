package ru.vit4liy.backend.modules.web.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;
import ru.vit4liy.base.model.intersections.EmployeeLocation;
import ru.vit4liy.rsc.misc.MultiId;

public class EmployeeLocationController extends ApiController {

    public EmployeeLocationController(Javalin app) {
        super(app);
    }

    @Override
    protected void initEndpoints() {
        get("", this::getAll);
        get("/byEmployee/{employeeId}", this::getByEmployee);
        get("/byLocation/{locationId}", this::getByLocation);
        get("/{employeeId}/{locationId}", this::getById);
        post("", this::create);
        put("", this::update);
        delete("/{employeeId}/{locationId}", this::delete);
    }

    @Override
    protected String path() {
        return "api/employeeLocation";
    }

    private void getAll(Context ctx) {
        try {
            sendOk(ctx, bus().getEmployeeLocationService().getAll(executor()));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getByEmployee(Context ctx) {
        try {
            long employeeId = parseLongParam(ctx, "employeeId");
            sendOk(ctx, bus().getEmployeeLocationService().findAllByIdA(executor(), employeeId));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getByLocation(Context ctx) {
        try {
            long locationId = parseLongParam(ctx, "locationId");
            sendOk(ctx, bus().getEmployeeLocationService().findAllByIdB(executor(), locationId));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getById(Context ctx) {
        try {
            long employeeId = parseLongParam(ctx, "employeeId");
            long locationId = parseLongParam(ctx, "locationId");
            MultiId<Long> mid = new MultiId<>(employeeId, locationId);
            bus().getEmployeeLocationService().getById(executor(), mid).ifPresentOrElse(
                    el -> sendOk(ctx, el),
                    () -> sendError(ctx, "EmployeeLocation not found")
            );
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void create(Context ctx) {
        try {
            EmployeeLocation el = ctx.bodyAsClass(EmployeeLocation.class);
            ru.vit4liy.rsc.misc.MultiId<Long> id = bus().getEmployeeLocationService().create(executor(), el);

            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("employeeId", id.getByIdx(0));
            result.put("locationId", id.getByIdx(1));

            sendOk(ctx, result);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void update(Context ctx) {
        try {
            EmployeeLocation el = ctx.bodyAsClass(EmployeeLocation.class);
            boolean ok = bus().getEmployeeLocationService().update(executor(), el);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void delete(Context ctx) {
        try {
            long employeeId = parseLongParam(ctx, "employeeId");
            long locationId = parseLongParam(ctx, "locationId");
            MultiId<Long> mid = new MultiId<>(employeeId, locationId);
            boolean ok = bus().getEmployeeLocationService().delete(executor(), mid);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }
}