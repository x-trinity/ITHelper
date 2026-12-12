package ru.vit4liy.backend.modules.web.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;

public class SessionController extends ApiController {
    public SessionController(Javalin app) {
        super(app);
    }

    @Override
    protected void initEndpoints() {
//        get("", this::getAll);
//        get("/{id}", this::getById);
//        get("/byUser/{username}", this::getByUser);
//        delete("/{id}", this::delete);
    }

    @Override
    protected String path() {
        return "api/session";
    }

    private void getAll(Context ctx) {
        try {
            sendOk(ctx, bus().getSessionService().getAll(executor()));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getById(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            bus().getSessionService().getById(executor(), id).ifPresentOrElse(
                    s -> sendOk(ctx, s),
                    () -> sendError(ctx, "Session not found")
            );
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getByUser(Context ctx) {
        try {
            String username = ctx.pathParam("username");
            sendOk(ctx, bus().getSessionService().findByUsername(executor(), username));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void delete(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            boolean ok = bus().getSessionService().delete(executor(), id);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }
}