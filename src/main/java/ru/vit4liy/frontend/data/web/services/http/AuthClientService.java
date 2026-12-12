package ru.vit4liy.frontend.data.web.services.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import ru.vit4liy.frontend.util.AuthTokenStore;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

public class AuthClientService {
    private final HttpClient client;
    private String baseUrl;
    private final ObjectMapper mapper;

    public AuthClientService(HttpClient client, String baseUrl, ObjectMapper mapper) {
        this.client = client;
        this.baseUrl = baseUrl;
        this.mapper = mapper;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public AuthResponse login(String username, String password, String device) throws Exception {
        Map<String, String> body = Map.of(
                "username", username,
                "password", password,
                "device", device
        );
        String json = mapper.writeValueAsString(body);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/auth/login"))
                .timeout(Duration.ofSeconds(5))
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .build();
        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        AuthResponse ar = mapper.readValue(resp.body(), AuthResponse.class);
        if (ar.status != 1) {
            throw new RuntimeException(ar.error != null ? ar.error : "Login failed");
        }
        return ar;
    }

    public AuthResponse refresh() throws Exception {
        String refreshToken = AuthTokenStore.getRefreshToken();
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new RuntimeException("No refresh token available");
        }
        Map<String, String> body = Map.of("refresh_token", refreshToken);
        String json = mapper.writeValueAsString(body);
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/auth/refresh"))
                .timeout(Duration.ofSeconds(5))
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .build();
        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        AuthResponse ar = mapper.readValue(resp.body(), AuthResponse.class);
        if (ar.status != 1) {
            throw new RuntimeException(ar.error != null ? ar.error : "Refresh failed");
        }
        return ar;
    }

    public void logout() throws Exception {
        String token = AuthTokenStore.getAccessToken();
        if (token == null) return;
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/auth/logout"))
                .timeout(Duration.ofSeconds(2))
                .POST(HttpRequest.BodyPublishers.ofString(""))
                .header("Authorization", "Bearer " + token)
                .header("Accept", "application/json")
                .build();
        client.send(req, HttpResponse.BodyHandlers.ofString());
    }
}