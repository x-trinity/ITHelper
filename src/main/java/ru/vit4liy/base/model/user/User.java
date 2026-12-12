package ru.vit4liy.base.model.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import ru.vit4liy.base.ServiceHash;
import ru.vit4liy.base.bus.ObjectEntity;
import ru.vit4liy.base.bus.services.UserBusService;
import ru.vit4liy.base.distribution.PrimaryId;
import ru.vit4liy.rsc.entity.DatabaseEntity;
import x.trinity.jwt.model.JwtUser;

@ObjectEntity(serviceInterface = UserBusService.class)
public class User implements DatabaseEntity, JwtUser {
    @PrimaryId
    private Long userId;
    private String username;
    private String passwordHash;
    private String role;
    private String plainPassword;

    public User(Long userId, String username, String passwordHash, String role) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public User() {
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    @Override
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public Long getId() {
        return userId;
    }

    @Override
    public void setId(Long aLong) {
        this.userId = aLong;
    }

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    @JsonIgnore
    public void setPassword(String password) {
        this.passwordHash = ServiceHash.hash(password, ServiceHash.createSalt());
    }

    @JsonProperty("password")
    public String getPlainPassword() {
        return plainPassword;
    }

    @JsonProperty("password")
    public void setPlainPassword(String plainPassword) {
        this.plainPassword = plainPassword;
    }
}