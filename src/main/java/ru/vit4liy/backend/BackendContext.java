package ru.vit4liy.backend;

import ru.vit4liy.base.bus.BackendDataBus;

public class BackendContext {
    private static BackendDataBus bus;

    public static void setBus(BackendDataBus b) {
        bus = b;
    }

    public static BackendDataBus getBus() {
        return bus;
    }
}