package ru.vit4liy.backend.modules.web.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;
import ru.vit4liy.base.model.intersections.DeviceLocation;
import ru.vit4liy.rsc.misc.MultiId;

public class DeviceLocationController extends ApiController {

    public DeviceLocationController(Javalin app) {
        super(app);
    }

    @Override
    protected void initEndpoints() {
        get("", this::getAll);
        get("/byDevice/{deviceId}", this::getByDevice);
        get("/byLocation/{locationId}", this::getByLocation);
        get("/{deviceId}/{locationId}", this::getById);
        post("", this::create);
        put("", this::update);
        delete("/{deviceId}/{locationId}", this::delete);
    }

    @Override
    protected String path() {
        return "api/deviceLocation";
    }

    private void getAll(Context ctx) {
        try {
            sendOk(ctx, bus().getDeviceLocationService().getAll(executor()));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getByDevice(Context ctx) {
        try {
            long deviceId = parseLongParam(ctx, "deviceId");
            sendOk(ctx, bus().getDeviceLocationService().findAllByIdA(executor(), deviceId));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getByLocation(Context ctx) {
        try {
            long locationId = parseLongParam(ctx, "locationId");
            sendOk(ctx, bus().getDeviceLocationService().findAllByIdB(executor(), locationId));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getById(Context ctx) {
        try {
            long deviceId = parseLongParam(ctx, "deviceId");
            long locationId = parseLongParam(ctx, "locationId");
            MultiId<Long> mid = new MultiId<>(deviceId, locationId);
            bus().getDeviceLocationService().getById(executor(), mid).ifPresentOrElse(
                    dl -> sendOk(ctx, dl),
                    () -> sendError(ctx, "DeviceLocation not found")
            );
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void create(Context ctx) {
        try {
            DeviceLocation dl = ctx.bodyAsClass(DeviceLocation.class);
            ru.vit4liy.rsc.misc.MultiId<Long> id = bus().getDeviceLocationService().create(executor(), dl);

            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("deviceId", id.getByIdx(0));
            result.put("locationId", id.getByIdx(1));

            sendOk(ctx, result);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }
    private void update(Context ctx) {
        try {
            DeviceLocation dl = ctx.bodyAsClass(DeviceLocation.class);
            boolean ok = bus().getDeviceLocationService().update(executor(), dl);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void delete(Context ctx) {
        try {
            long deviceId = parseLongParam(ctx, "deviceId");
            long locationId = parseLongParam(ctx, "locationId");
            MultiId<Long> mid = new MultiId<>(deviceId, locationId);
            boolean ok = bus().getDeviceLocationService().delete(executor(), mid);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }
}