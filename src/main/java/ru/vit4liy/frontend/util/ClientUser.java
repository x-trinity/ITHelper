package ru.vit4liy.frontend.util;

import ru.vit4liy.perm.Permissible;

public class ClientUser implements Permissible {
    private static Permissible clientUser;

    public static Permissible get() {
        if (clientUser == null) {
            clientUser = new ClientUser();
        }
        return clientUser;
    }

    @Override
    public String getGroupKey() {
        String role = AuthTokenStore.getCurrentRole();
        return (role == null || role.isBlank()) ? "default" : role;
    }
}