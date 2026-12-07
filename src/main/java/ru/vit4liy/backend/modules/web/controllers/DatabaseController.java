package ru.vit4liy.backend.modules.web.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;
import ru.vit4liy.web.Controller;

public class DatabaseController extends Controller {
    public DatabaseController(Javalin app) {
        super(app);
    }

    @Override
    protected void initEndpoints() {
        delete("removeAll", this::removeAll);
    }

    private void removeAll(Context context) throws Exception{

    }

    @Override
    protected String path() {
        return "";
    }
}
