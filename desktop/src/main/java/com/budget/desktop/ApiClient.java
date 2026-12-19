package com.budget.desktop;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import com.fasterxml.jackson.databind.ObjectMapper;

/** Shared asynchronous HTTP client for backend communication. */
public final class ApiClient {
    private static final String BASE_URL = System.getenv().getOrDefault("API_BASE_URL", "http://localhost:8080");
    private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private static final ObjectMapper JSON = new ObjectMapper();
    private static volatile String accessToken;

    private ApiClient() { }

    public static CompletableFuture<HttpResponse<String>> get(String path) {
        var builder = HttpRequest.newBuilder(URI.create(BASE_URL + path)).GET();
        if (accessToken != null) builder.header("Authorization", "Bearer " + accessToken);
        var request = builder.build();
        return CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString());
    }

    public static void setAccessToken(String token) { accessToken = token; }

    public static CompletableFuture<HttpResponse<String>> post(String path, Object body) {
        return sendJson("POST", path, body);
    }

    public static CompletableFuture<HttpResponse<String>> put(String path, Object body) {
        return sendJson("PUT", path, body);
    }

    public static CompletableFuture<HttpResponse<String>> delete(String path) {
        var builder = HttpRequest.newBuilder(URI.create(BASE_URL + path)).DELETE();
        if (accessToken != null) builder.header("Authorization", "Bearer " + accessToken);
        return CLIENT.sendAsync(builder.build(), BodyHandlers.ofString());
    }

    public static CompletableFuture<HttpResponse<byte[]>> getBytes(String path) {
        var builder = HttpRequest.newBuilder(URI.create(BASE_URL + path)).GET();
        if (accessToken != null) builder.header("Authorization", "Bearer " + accessToken);
        return CLIENT.sendAsync(builder.build(), BodyHandlers.ofByteArray());
    }

    private static CompletableFuture<HttpResponse<String>> sendJson(String method, String path, Object body) {
        try {
            String json = JSON.writeValueAsString(body);
            var request = HttpRequest.newBuilder(URI.create(BASE_URL + path)).header("Content-Type", "application/json");
            if (accessToken != null) request.header("Authorization", "Bearer " + accessToken);
            request.method(method, HttpRequest.BodyPublishers.ofString(json));
            return CLIENT.sendAsync(request.build(), BodyHandlers.ofString());
        } catch (Exception exception) {
            return CompletableFuture.failedFuture(exception);
        }
    }
}
