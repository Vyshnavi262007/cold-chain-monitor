package com.coldchain.gui;

import java.io.IOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/** HTTP client for the existing Spring Boot backend. The session cookie and CSRF token stay private to this class. */
public class ApiClient {
    private final String baseUrl;
    private final HttpClient http;
    private String csrf = "";

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.http = HttpClient.newBuilder().cookieHandler(new CookieManager()).followRedirects(HttpClient.Redirect.NEVER)
            .connectTimeout(Duration.ofSeconds(5)).build();
    }

    public static String query(String path, Map<String, String> params) {
        String q = params.entrySet().stream().filter(e -> e.getValue() != null && !e.getValue().isBlank())
            .map(e -> e.getKey() + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8)).collect(Collectors.joining("&"));
        return q.isEmpty() ? path : path + "?" + q;
    }

    private HttpRequest.Builder request(String path, String accept) {
        return HttpRequest.newBuilder(URI.create(baseUrl + path)).timeout(Duration.ofSeconds(20)).header("Accept", accept);
    }

    private <T> HttpResponse<T> send(HttpRequest r, HttpResponse.BodyHandler<T> handler) throws ApiException {
        try { return http.send(r, handler); }
        catch (HttpTimeoutException e) { throw new ApiException(0, "The server did not respond in time."); }
        catch (IOException e) { throw new ApiException(0, "Cannot reach the server at " + baseUrl + ". Is the backend running?"); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new ApiException(0, "The request was interrupted."); }
    }

    private static void checkStatus(int s) throws ApiException {
        if (s == 302 || s == 401) throw new ApiException(401, "Your session has expired. Please sign in again.");
        if (s == 403) throw new ApiException(403, "You do not have permission to do this.");
        if (s == 404) throw new ApiException(404, "The requested record was not found.");
        if (s >= 500) throw new ApiException(s, "The server reported an error. Please try again.");
        if (s >= 400) throw new ApiException(s, "The server rejected the request (" + s + ").");
    }

    private Map<String, Object> json(HttpResponse<String> r) throws ApiException {
        checkStatus(r.statusCode());
        try {
            Map<String, Object> m = Json.map(Json.parse(r.body()));
            if (m.get("_csrf") instanceof String t) csrf = t;
            return m;
        } catch (RuntimeException e) { throw new ApiException(500, "Unexpected response from the server."); }
    }

    public Map<String, Object> get(String path) throws ApiException {
        return json(send(request(path, "application/json").GET().build(), HttpResponse.BodyHandlers.ofString()));
    }

    public Map<String, Object> post(String path, Map<String, String> form) throws ApiException { return json(postForm(path, form)); }

    /** Raw form POST (used for the Spring Security login, which answers with a redirect). */
    public HttpResponse<String> postForm(String path, Map<String, String> form) throws ApiException {
        Map<String, String> f = new LinkedHashMap<>(form);
        f.put("_csrf", csrf);
        String body = f.entrySet().stream().map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8) + "=" + URLEncoder.encode(e.getValue() == null ? "" : e.getValue(), StandardCharsets.UTF_8))
            .collect(Collectors.joining("&"));
        return send(request(path, "application/json").header("Content-Type", "application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }

    public byte[] getBytes(String path) throws ApiException {
        HttpResponse<byte[]> r = send(request(path, "*/*").GET().build(), HttpResponse.BodyHandlers.ofByteArray());
        checkStatus(r.statusCode());
        return r.body();
    }
}
