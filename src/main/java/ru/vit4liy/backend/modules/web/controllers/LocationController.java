package ru.vit4liy.backend.modules.web.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;
import ru.vit4liy.base.model.location.Location;

public class LocationController extends ApiController {

    public LocationController(Javalin app) {
        super(app);
    }

    @Override
    protected void initEndpoints() {
        get("", this::getAll);
        get("/{id}", this::getById);
        get("/key/{key}", this::getByKey);
        get("/search/{displayNamePart}", this::searchByDisplayName);
        get("/children/{parentId}", this::getChildren);
        get("/children/root", this::getRootChildren);
        post("", this::create);
        put("/{id}", this::update);
        delete("/{id}", this::delete);
    }

    @Override
    protected String path() {
        return "api/location";
    }

    private void getAll(Context ctx) {
        try {
            sendOk(ctx, bus().getLocationService().getAll(executor()));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getById(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            bus().getLocationService().getById(executor(), id).ifPresentOrElse(
                    l -> sendOk(ctx, l),
                    () -> sendError(ctx, "Location not found")
            );
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getByKey(Context ctx) {
        try {
            String key = ctx.pathParam("key");
            bus().getLocationService().getLocationByKey(executor(), key).ifPresentOrElse(
                    l -> sendOk(ctx, l),
                    () -> sendError(ctx, "Location not found")
            );
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void searchByDisplayName(Context ctx) {
        try {
            String part = ctx.pathParam("displayNamePart");
            sendOk(ctx, bus().getLocationService().searchLocationsByDisplayName(executor(), part));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getChildren(Context ctx) {
        try {
            long parentId = parseLongParam(ctx, "parentId");
            sendOk(ctx, bus().getLocationService().getChildLocations(executor(), parentId));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getRootChildren(Context ctx) {
        try {
            sendOk(ctx, bus().getLocationService().getChildLocations(executor(), null));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void create(Context ctx) {
        try {
            Location location = ctx.bodyAsClass(Location.class);
            long id = bus().getLocationService().create(executor(), location);
            sendOk(ctx, id);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void update(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            Location location = ctx.bodyAsClass(Location.class);
            location.setId(id);
            boolean ok = bus().getLocationService().update(executor(), location);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void delete(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            boolean ok = bus().getLocationService().delete(executor(), id);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }
}