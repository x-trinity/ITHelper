package ru.vit4liy.backend.modules.web.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;
import ru.vit4liy.base.model.device.Device;

public class DeviceController extends ApiController {

    public DeviceController(Javalin app) {
        super(app);
    }

    @Override
    protected void initEndpoints() {
        get("", this::getAll);
        get("/{id}", this::getById);
        get("/serial/{serial}", this::getBySerial);
        get("/inventory/{inventory}", this::getByInventory);
        get("/type/{typeId}", this::getByType);
        get("/status/{status}", this::getByStatus);
        get("/ip/{ip}", this::getByIp);
        get("/os/{osId}", this::getByOs);
        post("", this::create);
        put("/{id}", this::update);
        delete("/{id}", this::delete);
    }

    @Override
    protected String path() {
        return "api/device";
    }

    private void getAll(Context ctx) {
        try {
            sendOk(ctx, bus().getDeviceService().getAll(executor()));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getById(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            bus().getDeviceService().getById(executor(), id).ifPresentOrElse(
                    d -> sendOk(ctx, d),
                    () -> sendError(ctx, "Device not found")
            );
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getBySerial(Context ctx) {
        try {
            String serial = ctx.pathParam("serial");
            bus().getDeviceService().getDeviceBySerial(executor(), serial).ifPresentOrElse(
                    d -> sendOk(ctx, d),
                    () -> sendError(ctx, "Device not found")
            );
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getByInventory(Context ctx) {
        try {
            String inventory = ctx.pathParam("inventory");
            bus().getDeviceService().getDeviceByInventory(executor(), inventory).ifPresentOrElse(
                    d -> sendOk(ctx, d),
                    () -> sendError(ctx, "Device not found")
            );
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getByType(Context ctx) {
        try {
            long typeId = parseLongParam(ctx, "typeId");
            sendOk(ctx, bus().getDeviceService().getDevicesByTypeId(executor(), typeId));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getByStatus(Context ctx) {
        try {
            String status = ctx.pathParam("status");
            sendOk(ctx, bus().getDeviceService().getDevicesByStatus(executor(), status));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getByIp(Context ctx) {
        try {
            String ip = ctx.pathParam("ip");
            sendOk(ctx, bus().getDeviceService().getDevicesByIp(executor(), ip));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getByOs(Context ctx) {
        try {
            long osId = parseLongParam(ctx, "osId");
            sendOk(ctx, bus().getDeviceService().getDevicesByOsId(executor(), osId));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void create(Context ctx) {
        try {
            Device device = ctx.bodyAsClass(Device.class);
            long id = bus().getDeviceService().create(executor(), device);
            sendOk(ctx, id);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void update(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            Device device = ctx.bodyAsClass(Device.class);
            device.setId(id);
            boolean ok = bus().getDeviceService().update(executor(), device);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void delete(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            boolean ok = bus().getDeviceService().delete(executor(), id);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }
}