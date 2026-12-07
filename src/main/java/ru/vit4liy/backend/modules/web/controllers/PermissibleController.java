package ru.vit4liy.backend.modules.web.controllers;

import io.javalin.Javalin;
import ru.vit4liy.web.Controller;

public abstract class PermissibleController extends Controller {
    public PermissibleController(Javalin app) {
        super(app);
    }


}
