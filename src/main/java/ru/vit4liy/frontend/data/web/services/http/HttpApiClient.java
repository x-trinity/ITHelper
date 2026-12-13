package ru.vit4liy.frontend.data.web.services.http;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.vit4liy.base.web.ApiResponse;
import ru.vit4liy.frontend.util.AuthRequiredException;
import ru.vit4liy.frontend.util.AuthTokenStore;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Optional;

public class HttpApiClient {
    protected final HttpClient client;
    protected String baseUrl;
    protected final ObjectMapper mapper;
    private static final Object REFRESH_LOCK = new Object();
    private static AuthClientService authService;

    public HttpApiClient(HttpClient client, String baseUrl, ObjectMapper mapper) {
        this.client = client;
        this.baseUrl = baseUrl;
        this.mapper = mapper;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public static void setAuthService(AuthClientService service) {
        authService = service;
    }

    public static AuthClientService getAuthService() {
        return authService;
    }

    protected HttpRequest.Builder authenticatedRequest(String path) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .header("Accept", "application/json");
        String token = AuthTokenStore.getAccessToken();
        if (token != null && !token.isBlank()) {
            builder.header("Authorization", "Bearer " + token);
        }
        return builder;
    }

    private boolean tryRefresh() {
        synchronized (REFRESH_LOCK) {
            if (authService == null) return false;
            try {
                AuthResponse ar = authService.refresh();
                if (ar.status == 1) {
                    AuthTokenStore.updateAccessToken(ar.accessToken);
                    AuthTokenStore.setTokens(
                            ar.accessToken,
                            ar.refreshToken,
                            ar.user != null ? ar.user.username : AuthTokenStore.getCurrentUsername(),
                            ar.user != null ? ar.user.role : AuthTokenStore.getCurrentRole(),
                            ar.user != null ? ar.user.roleDisplayName : AuthTokenStore.getCurrentRoleDisplayName(),
                            ar.user != null && ar.user.permissions != null ? ar.user.permissions : AuthTokenStore.getCurrentPermissions()
                    );
                    return true;
                }
            } catch (Exception e) {
            }
            return false;
        }
    }

    private <T> HttpResponse<String> sendWithAuthRetry(HttpRequest req) throws Exception {
        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() == 401 && AuthTokenStore.getRefreshToken() != null) {
            if (tryRefresh()) {
                HttpRequest newReq = rebuildWithNewToken(req);
                resp = client.send(newReq, HttpResponse.BodyHandlers.ofString());
            }
        }
        if (resp.statusCode() == 401) {
            throw new AuthRequiredException("Access token is invalid or expired. Please log in again.");
        }
        return resp;
    }

    private HttpRequest rebuildWithNewToken(HttpRequest original) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(original.uri())
                .header("Accept", "application/json")
                .header("Authorization", "Bearer " + AuthTokenStore.getAccessToken());
        original.method().equalsIgnoreCase("POST");
        original.bodyPublisher().ifPresentOrElse(
                bp -> builder.method(original.method(), bp),
                () -> builder.method(original.method(), HttpRequest.BodyPublishers.noBody())
        );
        return builder.build();
    }

    protected <T> T getSingle(String path, Class<T> type) throws Exception {
        HttpRequest req = authenticatedRequest(path).GET().build();
        HttpResponse<String> resp = sendWithAuthRetry(req);
        String body = resp.body();
        if (body == null || body.isBlank()) {
            throw new RuntimeException("Пустой ответ от сервера (код " + resp.statusCode() + ") для запроса: " + path);
        }
        JavaType responseType = mapper.getTypeFactory().constructParametricType(ApiResponse.class, type);
        ApiResponse<T> ar = mapper.readValue(body, responseType);
        if (ar.status != 1) {
            throw new RuntimeException(ar.error != null ? ar.error : "Unknown server error");
        }
        return ar.data;
    }

    protected <T> Optional<T> getOptional(String path, Class<T> type) {
        try {
            HttpRequest req = authenticatedRequest(path).GET().build();
            HttpResponse<String> resp = sendWithAuthRetry(req);
            String body = resp.body();
            if (body == null || body.isBlank()) {
                throw new RuntimeException("Пустой ответ от сервера (код " + resp.statusCode() + ") для запроса: " + path);
            }
            JavaType responseType = mapper.getTypeFactory().constructParametricType(ApiResponse.class, type);
            ApiResponse<T> ar = mapper.readValue(body, responseType);
            if (ar.status != 1) {
                String err = ar.error != null ? ar.error.toLowerCase() : "";
                if (err.contains("not found")) return Optional.empty();
                throw new RuntimeException(ar.error != null ? ar.error : "Unknown server error");
            }
            return Optional.ofNullable(ar.data);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("HTTP request failed: " + e.getMessage(), e);
        }
    }

    protected <T> List<T> getList(String path, Class<T> elementType) throws Exception {
        HttpRequest req = authenticatedRequest(path).GET().build();
        HttpResponse<String> resp = sendWithAuthRetry(req);
        String body = resp.body();
        if (body == null || body.isBlank()) {
            throw new RuntimeException("Пустой ответ от сервера (код " + resp.statusCode() + ") для запроса: " + path);
        }
        JavaType listType = mapper.getTypeFactory().constructCollectionType(List.class, elementType);
        JavaType responseType = mapper.getTypeFactory().constructParametricType(ApiResponse.class, listType);
        ApiResponse<List<T>> ar = mapper.readValue(body, responseType);
        if (ar.status != 1) {
            throw new RuntimeException(ar.error != null ? ar.error : "Unknown server error");
        }
        return ar.data != null ? ar.data : List.of();
    }

    protected <T> long postForLong(String path, T body) throws Exception {
        String json = mapper.writeValueAsString(body);
        HttpRequest req = authenticatedRequest(path)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .header("Content-Type", "application/json")
                .build();
        HttpResponse<String> resp = sendWithAuthRetry(req);
        String respBody = resp.body();
        if (respBody == null || respBody.isBlank()) {
            throw new RuntimeException("Пустой ответ от сервера (код " + resp.statusCode() + ") для запроса: " + path);
        }
        JavaType responseType = mapper.getTypeFactory().constructParametricType(ApiResponse.class, Long.class);
        ApiResponse<Long> ar = mapper.readValue(respBody, responseType);
        if (ar.status != 1) {
            throw new RuntimeException(ar.error != null ? ar.error : "Unknown server error");
        }
        return ar.data;
    }

    protected <T, R> R postForObject(String path, T body, Class<R> resultType) throws Exception {
        String json = mapper.writeValueAsString(body);
        HttpRequest req = authenticatedRequest(path)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .header("Content-Type", "application/json")
                .build();
        HttpResponse<String> resp = sendWithAuthRetry(req);
        String respBody = resp.body();
        if (respBody == null || respBody.isBlank()) {
            throw new RuntimeException("Пустой ответ от сервера (код " + resp.statusCode() + ") для запроса: " + path);
        }
        JavaType responseType = mapper.getTypeFactory().constructParametricType(ApiResponse.class, resultType);
        ApiResponse<R> ar = mapper.readValue(respBody, responseType);
        if (ar.status != 1) {
            throw new RuntimeException(ar.error != null ? ar.error : "Unknown server error");
        }
        return ar.data;
    }

    protected <T> boolean putForBoolean(String path, T body) throws Exception {
        String json = mapper.writeValueAsString(body);
        HttpRequest req = authenticatedRequest(path)
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .header("Content-Type", "application/json")
                .build();
        HttpResponse<String> resp = sendWithAuthRetry(req);
        String respBody = resp.body();
        if (respBody == null || respBody.isBlank()) {
            throw new RuntimeException("Пустой ответ от сервера (код " + resp.statusCode() + ") для запроса: " + path);
        }
        JavaType responseType = mapper.getTypeFactory().constructParametricType(ApiResponse.class, Boolean.class);
        ApiResponse<Boolean> ar = mapper.readValue(respBody, responseType);
        if (ar.status != 1) {
            throw new RuntimeException(ar.error != null ? ar.error : "Unknown server error");
        }
        return ar.data != null && ar.data;
    }

    protected boolean deleteForBoolean(String path) throws Exception {
        HttpRequest req = authenticatedRequest(path).DELETE().build();
        HttpResponse<String> resp = sendWithAuthRetry(req);
        String respBody = resp.body();
        if (respBody == null || respBody.isBlank()) {
            throw new RuntimeException("Пустой ответ от сервера (код " + resp.statusCode() + ") для запроса: " + path);
        }
        JavaType responseType = mapper.getTypeFactory().constructParametricType(ApiResponse.class, Boolean.class);
        ApiResponse<Boolean> ar = mapper.readValue(respBody, responseType);
        if (ar.status != 1) {
            throw new RuntimeException(ar.error != null ? ar.error : "Unknown server error");
        }
        return ar.data != null && ar.data;
    }
}