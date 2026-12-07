package ru.vit4liy.base.model.user;

import ru.vit4liy.jwt.JwtClient;

public class Client implements JwtClient {
    private final String title;

    public Client(String title) {
        this.title = title;
    }

    @Override
    public String getTitle() {
        return title;
    }
}
