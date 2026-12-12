package ru.vit4liy.backend.modules.web.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;
import ru.vit4liy.base.model.user.User;

public class UserController extends ApiController {
    public UserController(Javalin app) {
        super(app);
    }

    @Override
    protected void initEndpoints() {
//        get("", this::getAll);
//        get("/{id}", this::getById);
//        get("/username/{username}", this::getByUsername);
//        post("", this::create);
//        put("/{id}", this::update);
//        delete("/{id}", this::delete);
    }

    @Override
    protected String path() {
        return "api/user";
    }

    private void getAll(Context ctx) {
        try {
            sendOk(ctx, bus().getUserService().getAll(executor()));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getById(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            bus().getUserService().getById(executor(), id).ifPresentOrElse(
                    u -> sendOk(ctx, u),
                    () -> sendError(ctx, "User not found")
            );
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getByUsername(Context ctx) {
        try {
            String username = ctx.pathParam("username");
            bus().getUserService().findByUsername(executor(), username).ifPresentOrElse(
                    u -> sendOk(ctx, u),
                    () -> sendError(ctx, "User not found")
            );
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void create(Context ctx) {
        try {
            User user = ctx.bodyAsClass(User.class);

            if (user.getPlainPassword() == null || user.getPlainPassword().isBlank()) {
                sendError(ctx, "Password is required!");
                return;
            }

            if (bus().getUserService().findByUsername(executor(), user.getUsername()).isPresent()) {
                sendError(ctx, "User with username " + user.getUsername() + " already exists!");
                return;
            }

            user.setPassword(user.getPlainPassword());

            long id = bus().getUserService().create(executor(), user);
            sendOk(ctx, id);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void update(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            User user = ctx.bodyAsClass(User.class);
            user.setId(id);

            if (user.getPlainPassword() != null && !user.getPlainPassword().isBlank()) {
                user.setPassword(user.getPlainPassword());
            } else {
                User oldUser = bus().getUserService().getById(executor(), id)
                        .orElseThrow(() -> new Exception("User not found"));
                user.setPasswordHash(oldUser.getPasswordHash());
            }

            boolean ok = bus().getUserService().update(executor(), user);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void delete(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            boolean ok = bus().getUserService().delete(executor(), id);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }
}