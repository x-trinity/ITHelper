package ru.vit4liy.base.model.session;

import ru.vit4liy.base.bus.ObjectEntity;
import ru.vit4liy.base.bus.services.SessionBusService;
import ru.vit4liy.base.distribution.PrimaryId;
import ru.vit4liy.rsc.entity.DatabaseEntity;

@ObjectEntity(serviceInterface = SessionBusService.class)
public class Session implements DatabaseEntity {
    @PrimaryId
    private Long sessionId;
    private String device;
    private String username;
    private String refreshToken;

    public Session(Long sessionId, String device, String username, String refreshToken) {
        this.sessionId = sessionId;
        this.device = device;
        this.username = username;
        this.refreshToken = refreshToken;
    }

    public Session() {
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public String getDevice() {
        return device;
    }

    public void setDevice(String device) {
        this.device = device;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    @Override
    public Long getId() {
        return sessionId;
    }

    @Override
    public void setId(Long aLong) {
        this.sessionId = aLong;
    }
}
