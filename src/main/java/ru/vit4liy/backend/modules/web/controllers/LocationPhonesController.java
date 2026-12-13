package ru.vit4liy.backend.modules.web.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;
import ru.vit4liy.base.model.intersections.LocationPhone;
import ru.vit4liy.rsc.misc.MultiId;

public class LocationPhonesController extends ApiController {

    public LocationPhonesController(Javalin app) {
        super(app);
    }

    @Override
    protected void initEndpoints() {
        get("", this::getAll);
        get("/byLocation/{locationId}", this::getByLocation);
        get("/byPhone/{phoneId}", this::getByPhone);
        get("/{locationId}/{phoneId}", this::getById);
        post("", this::create);
        put("", this::update);
        delete("/{locationId}/{phoneId}", this::delete);
    }

    @Override
    protected String path() {
        return "api/locationPhone";
    }

    private void getAll(Context ctx) {
        try {
            sendOk(ctx, bus().getLocationPhoneService().getAll(executor()));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getByLocation(Context ctx) {
        try {
            long locationId = parseLongParam(ctx, "locationId");
            sendOk(ctx, bus().getLocationPhoneService().findAllByIdA(executor(), locationId));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getByPhone(Context ctx) {
        try {
            long phoneId = parseLongParam(ctx, "phoneId");
            sendOk(ctx, bus().getLocationPhoneService().findAllByIdB(executor(), phoneId));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getById(Context ctx) {
        try {
            long locationId = parseLongParam(ctx, "locationId");
            long phoneId = parseLongParam(ctx, "phoneId");
            MultiId<Long> mid = new MultiId<>(locationId, phoneId);
            bus().getLocationPhoneService().getById(executor(), mid).ifPresentOrElse(
                    lp -> sendOk(ctx, lp),
                    () -> sendError(ctx, "LocationPhone not found")
            );
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void create(Context ctx) {
        try {
            LocationPhone lp = ctx.bodyAsClass(LocationPhone.class);
            ru.vit4liy.rsc.misc.MultiId<Long> id = bus().getLocationPhoneService().create(executor(), lp);

            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("locationId", id.getByIdx(0));
            result.put("phoneId", id.getByIdx(1));

            sendOk(ctx, result);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void update(Context ctx) {
        try {
            LocationPhone lp = ctx.bodyAsClass(LocationPhone.class);
            boolean ok = bus().getLocationPhoneService().update(executor(), lp);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void delete(Context ctx) {
        try {
            long locationId = parseLongParam(ctx, "locationId");
            long phoneId = parseLongParam(ctx, "phoneId");
            MultiId<Long> mid = new MultiId<>(locationId, phoneId);
            boolean ok = bus().getLocationPhoneService().delete(executor(), mid);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }
}