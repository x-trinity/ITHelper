package ru.vit4liy.backend.modules.web.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;
import ru.vit4liy.base.model.type.Type;

public class TypeController extends ApiController {

    public TypeController(Javalin app) {
        super(app);
    }

    @Override
    protected void initEndpoints() {
        get("", this::getAll);
        get("/{id}", this::getById);
        get("/name/{displayName}", this::getByDisplayName);
        post("", this::create);
        put("/{id}", this::update);
        delete("/{id}", this::delete);
    }

    @Override
    protected String path() {
        return "api/type";
    }

    private void getAll(Context ctx) {
        try {
            sendOk(ctx, bus().getTypeService().getAll(executor()));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getById(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            bus().getTypeService().getById(executor(), id).ifPresentOrElse(
                    t -> sendOk(ctx, t),
                    () -> sendError(ctx, "Type not found")
            );
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getByDisplayName(Context ctx) {
        try {
            String displayName = ctx.pathParam("displayName");
            bus().getTypeService().getTypeByDisplayName(executor(), displayName).ifPresentOrElse(
                    t -> sendOk(ctx, t),
                    () -> sendError(ctx, "Type not found")
            );
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void create(Context ctx) {
        try {
            Type type = ctx.bodyAsClass(Type.class);
            long id = bus().getTypeService().create(executor(), type);
            sendOk(ctx, id);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void update(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            Type type = ctx.bodyAsClass(Type.class);
            type.setId(id);
            boolean ok = bus().getTypeService().update(executor(), type);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void delete(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            boolean ok = bus().getTypeService().delete(executor(), id);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }
}