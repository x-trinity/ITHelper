package ru.vit4liy.backend.modules.web.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;
import ru.vit4liy.base.model.device.system.OSystem;

public class OSystemController extends ApiController {

    public OSystemController(Javalin app) {
        super(app);
    }

    @Override
    protected void initEndpoints() {
        get("", this::getAll);
        get("/{id}", this::getById);
        post("", this::create);
        put("/{id}", this::update);
        delete("/{id}", this::delete);
    }

    @Override
    protected String path() {
        return "api/os";
    }

    private void getAll(Context ctx) {
        try {
            sendOk(ctx, bus().getOSystemService().getAll(executor()));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getById(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            bus().getOSystemService().getById(executor(), id).ifPresentOrElse(
                    os -> sendOk(ctx, os),
                    () -> sendError(ctx, "OSystem not found")
            );
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void create(Context ctx) {
        try {
            OSystem os = ctx.bodyAsClass(OSystem.class);
            long id = bus().getOSystemService().create(executor(), os);
            sendOk(ctx, id);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void update(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            OSystem os = ctx.bodyAsClass(OSystem.class);
            os.setId(id);
            boolean ok = bus().getOSystemService().update(executor(), os);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void delete(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            boolean ok = bus().getOSystemService().delete(executor(), id);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }
}