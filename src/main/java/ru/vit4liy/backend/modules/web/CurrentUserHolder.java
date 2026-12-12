package ru.vit4liy.backend.modules.web;

import ru.vit4liy.perm.Permissible;

public class CurrentUserHolder {
    private static final ThreadLocal<Permissible> currentUser = new ThreadLocal<>();

    public static void set(Permissible permissible) {
        currentUser.set(permissible);
    }

    public static Permissible get() {
        return currentUser.get();
    }

    public static void clear() {
        currentUser.remove();
    }
}