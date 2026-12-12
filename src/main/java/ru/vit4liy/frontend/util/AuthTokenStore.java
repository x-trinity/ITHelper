package ru.vit4liy.frontend.util;

public final class AuthTokenStore {
    private static String accessToken;
    private static String refreshToken;
    private static String currentUsername;
    private static String currentRole;

    private AuthTokenStore() {}

    public static String getAccessToken() { return accessToken; }
    public static String getRefreshToken() { return refreshToken; }
    public static String getCurrentUsername() { return currentUsername; }
    public static String getCurrentRole() { return currentRole; }

    public static void setTokens(String accessToken, String refreshToken, String username, String role) {
        AuthTokenStore.accessToken = accessToken;
        System.out.println(accessToken);
        AuthTokenStore.refreshToken = refreshToken;
        AuthTokenStore.currentUsername = username;
        AuthTokenStore.currentRole = role;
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

    public static void clear() {
        accessToken = null;
        refreshToken = null;
        currentUsername = null;
        currentRole = null;
    }
}