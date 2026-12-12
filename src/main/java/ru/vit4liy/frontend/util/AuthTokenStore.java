package ru.vit4liy.frontend.util;

import java.util.ArrayList;
import java.util.List;

public final class AuthTokenStore {
    private static String accessToken;
    private static String refreshToken;
    private static String currentUsername;
    private static String currentRole;
    private static String currentRoleDisplayName;
    private static List<String> currentPermissions;

    private AuthTokenStore() {}

    public static String getAccessToken() { return accessToken; }
    public static String getRefreshToken() { return refreshToken; }
    public static String getCurrentUsername() { return currentUsername; }
    public static String getCurrentRole() { return currentRole; }
    public static String getCurrentRoleDisplayName() {
        return currentRoleDisplayName != null ? currentRoleDisplayName : currentRole;
    }
    public static List<String> getCurrentPermissions() {
        return currentPermissions != null ? currentPermissions : new ArrayList<>();
    }

    public static void setTokens(String accessToken, String refreshToken, String username, String role, String roleDisplayName, List<String> permissions) {
        AuthTokenStore.accessToken = accessToken;
        AuthTokenStore.refreshToken = refreshToken;
        AuthTokenStore.currentUsername = username;
        AuthTokenStore.currentRole = role;
        AuthTokenStore.currentRoleDisplayName = roleDisplayName;
        AuthTokenStore.currentPermissions = permissions != null ? new ArrayList<>(permissions) : new ArrayList<>();
    }

    public static void updateAccessToken(String newAccessToken) {
        AuthTokenStore.accessToken = newAccessToken;
    }

    public static boolean hasAccessToken() {
        return accessToken != null && !accessToken.isBlank();
    }

    public static boolean isLoggedIn() {
        return hasAccessToken() && currentUsername != null;
    }

    public static boolean hasPermission(String permission) {
        if (currentPermissions == null) return false;
        for (String p : currentPermissions) {
            if (p.equals(permission)) return true;
            if (p.equals("*")) return true;
            if (p.endsWith(".*")) {
                String prefix = p.substring(0, p.length() - 2);
                if (permission.equals(prefix) || permission.startsWith(prefix + ".")) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void clear() {
        accessToken = null;
        refreshToken = null;
        currentUsername = null;
        currentRole = null;
        currentRoleDisplayName = null;
        currentPermissions = null;
    }
}