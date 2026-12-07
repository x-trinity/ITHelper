package ru.vit4liy.base.model.user;

import java.util.Objects;

public class ClientUserPair {
    private final String device;
    private final String username;

    public ClientUserPair(String device, String username) {
        this.device = device;
        this.username = username;
    }

    public String getDevice() {
        return device;
    }

    public String getUsername() {
        return username;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        ClientUserPair that = (ClientUserPair) object;
        return Objects.equals(device, that.device) && Objects.equals(username, that.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(device, username);
    }

    @Override
    public String toString() {
        return "DeviceUserPair{" +
                "device='" + device + '\'' +
                ", username='" + username + '\'' +
                '}';
    }
}

