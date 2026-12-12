package ru.vit4liy.backend.modules.web.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;
import ru.vit4liy.base.model.typemark.TypeMark;

public class TypeMarkController extends ApiController {

    public TypeMarkController(Javalin app) {
        super(app);
    }

    @Override
    protected void initEndpoints() {
        get("", this::getAll);
        get("/{id}", this::getById);
        get("/type/{typeId}", this::getByType);
        get("/name/{displayName}", this::getByDisplayName);
        post("", this::create);
        put("/{id}", this::update);
        delete("/{id}", this::delete);
    }

    @Override
    protected String path() {
        return "api/typemark";
    }

    private void getAll(Context ctx) {
        try {
            sendOk(ctx, bus().getTypeMarkService().getAll(executor()));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getById(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            bus().getTypeMarkService().getById(executor(), id).ifPresentOrElse(
                    tm -> sendOk(ctx, tm),
                    () -> sendError(ctx, "TypeMark not found")
            );
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getByType(Context ctx) {
        try {
            long typeId = parseLongParam(ctx, "typeId");
            sendOk(ctx, bus().getTypeMarkService().getTypeMarksByTypeId(executor(), typeId));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getByDisplayName(Context ctx) {
        try {
            String displayName = ctx.pathParam("displayName");
            bus().getTypeMarkService().getTypeMarkByDisplayName(executor(), displayName).ifPresentOrElse(
                    tm -> sendOk(ctx, tm),
                    () -> sendError(ctx, "TypeMark not found")
            );
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void create(Context ctx) {
        try {
            TypeMark mark = ctx.bodyAsClass(TypeMark.class);
            long id = bus().getTypeMarkService().create(executor(), mark);
            sendOk(ctx, id);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void update(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            TypeMark mark = ctx.bodyAsClass(TypeMark.class);
            mark.setId(id);
            boolean ok = bus().getTypeMarkService().update(executor(), mark);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void delete(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            boolean ok = bus().getTypeMarkService().delete(executor(), id);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }
}