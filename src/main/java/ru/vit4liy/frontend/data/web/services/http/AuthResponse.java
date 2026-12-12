package ru.vit4liy.frontend.data.web.services.http;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AuthResponse {
    public int status;
    public String error;
    @JsonProperty("access_token")
    public String accessToken;
    @JsonProperty("refresh_token")
    public String refreshToken;
    @JsonProperty("token_type")
    public String tokenType;
    @JsonProperty("expires_in")
    public long expiresIn;
    public UserInfo user;

    public static class UserInfo {
        public String username;
        public String role;
    }
}