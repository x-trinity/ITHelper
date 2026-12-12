package ru.vit4liy.backend.modules.web.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;
import ru.vit4liy.base.model.phone.Phone;

public class PhoneController extends ApiController {

    public PhoneController(Javalin app) {
        super(app);
    }

    @Override
    protected void initEndpoints() {
        get("", this::getAll);
        get("/{id}", this::getById);
        get("/corp/{corpNumber}", this::getByCorpNumber);
        get("/public/{publicNumber}", this::getByPublicNumber);
        get("/ip/{ip}", this::getByIp);
        post("", this::create);
        put("/{id}", this::update);
        delete("/{id}", this::delete);
    }

    @Override
    protected String path() {
        return "api/phone";
    }

    private void getAll(Context ctx) {
        try {
            sendOk(ctx, bus().getPhoneService().getAll(executor()));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getById(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            bus().getPhoneService().getById(executor(), id).ifPresentOrElse(
                    p -> sendOk(ctx, p),
                    () -> sendError(ctx, "Phone not found")
            );
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getByCorpNumber(Context ctx) {
        try {
            String corpNumber = ctx.pathParam("corpNumber");
            bus().getPhoneService().getPhoneByCorpNumber(executor(), corpNumber).ifPresentOrElse(
                    p -> sendOk(ctx, p),
                    () -> sendError(ctx, "Phone not found")
            );
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getByPublicNumber(Context ctx) {
        try {
            String publicNumber = ctx.pathParam("publicNumber");
            bus().getPhoneService().getPhoneByPublicNumber(executor(), publicNumber).ifPresentOrElse(
                    p -> sendOk(ctx, p),
                    () -> sendError(ctx, "Phone not found")
            );
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void getByIp(Context ctx) {
        try {
            String ip = ctx.pathParam("ip");
            sendOk(ctx, bus().getPhoneService().getPhonesByIp(executor(), ip));
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void create(Context ctx) {
        try {
            Phone phone = ctx.bodyAsClass(Phone.class);
            long id = bus().getPhoneService().create(executor(), phone);
            sendOk(ctx, id);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void update(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            Phone phone = ctx.bodyAsClass(Phone.class);
            phone.setId(id);
            boolean ok = bus().getPhoneService().update(executor(), phone);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }

    private void delete(Context ctx) {
        try {
            long id = parseLongParam(ctx, "id");
            boolean ok = bus().getPhoneService().delete(executor(), id);
            sendOk(ctx, ok);
        } catch (Exception e) {
            handleException(ctx, e);
        }
    }
}