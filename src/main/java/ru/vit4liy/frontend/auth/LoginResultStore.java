package ru.vit4liy.frontend.auth;

public class LoginResultStore {
    private static boolean loggedIn;
    private static boolean localServer;
    private static String host;
    private static int port;
    private static String username;
    private static String password;
    private static String device;

    private LoginResultStore() {}

    public static void set(boolean loggedIn, boolean localServer, String host, int port,
                           String username, String password, String device) {
        LoginResultStore.loggedIn = loggedIn;
        LoginResultStore.localServer = localServer;
        LoginResultStore.host = host;
        LoginResultStore.port = port;
        LoginResultStore.username = username;
        LoginResultStore.password = password;
        LoginResultStore.device = device;
    }

    public static boolean isLoggedIn() { return loggedIn; }
    public static boolean isLocalServer() { return localServer; }
    public static String getHost() { return host; }
    public static int getPort() { return port; }
    public static String getUsername() { return username; }
    public static String getPassword() { return password; }
    public static String getDevice() { return device; }

    public static void clear() {
        loggedIn = false;
        localServer = false;
        host = null;
        port = 0;
        username = null;
        password = null;
        device = null;
    }
}