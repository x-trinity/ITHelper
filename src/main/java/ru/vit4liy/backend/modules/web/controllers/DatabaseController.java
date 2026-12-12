package ru.vit4liy.backend.modules.web.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;

public class DatabaseController extends ApiController {

    public DatabaseController(Javalin app) {
        super(app);
    }

    @Override
    protected void initEndpoints() {
        delete("removeAll", this::removeAll);
    }

    @Override
    protected String path() {
        return "api/database";
    }

    private void removeAll(Context ctx) {
        try {
            bus().getDatabaseService().removeAll(executor());
            sendOk(ctx, true);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }
}