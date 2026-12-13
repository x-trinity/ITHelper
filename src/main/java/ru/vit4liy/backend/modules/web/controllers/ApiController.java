package ru.vit4liy.backend.modules.web.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;
import ru.vit4liy.backend.BackendContext;
import ru.vit4liy.backend.modules.web.CurrentUserHolder;
import ru.vit4liy.base.bus.BackendDataBus;
import ru.vit4liy.base.web.ApiResponse;
import ru.vit4liy.perm.Permissible;
import ru.vit4liy.web.Controller;

public abstract class ApiController extends Controller {
    public ApiController(Javalin app) {
        super(app);
    }

    protected BackendDataBus bus() {
        BackendDataBus bus = BackendContext.getBus();
        if (bus == null) {
            throw new IllegalStateException("BackendDataBus is not initialized. Ensure BackendContext.setBus() was called.");
        }
        return bus;
    }

    protected Permissible executor() {
        Permissible current = CurrentUserHolder.get();
        if (current == null) {
            throw new IllegalStateException("No authenticated user in current context");
        }
        return current;
    }

    protected void sendOk(Context ctx, Object data) {
        ctx.json(ApiResponse.ok(data));
    }

    protected void sendError(Context ctx, String message) {
        ctx.json(ApiResponse.error(message));
    }

    protected void handleException(Context ctx, Exception e) {
        e.printStackTrace();
        String msg = e.getMessage();
        if (msg == null || msg.isBlank()) {
            msg = e.getClass().getSimpleName();
        }
        sendError(ctx, msg);
    }

    protected long parseLongParam(Context ctx, String name) {
        String value = ctx.pathParam(name);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Parameter '" + name + "' is missing");
        }
        return Long.parseLong(value.trim());
    }

    protected int parseIntParam(Context ctx, String name) {
        String value = ctx.pathParam(name);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Parameter '" + name + "' is missing");
        }
        return Integer.parseInt(value.trim());
    }
}