package com.coldchain.gui;

import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Signs in through the existing Spring Security form login and the existing MFA step. */
public class AuthService implements Contracts.AuthenticationService {
    private final ApiClient api;

    public AuthService(ApiClient api) { this.api = api; }

    @Override
    public List<String> availableRoles() throws ApiException {
        List<String> roles = new ArrayList<>();
        for (Object o : Json.list(api.get("/login").get("roles"))) roles.add(String.valueOf(o));
        return roles;
    }

    @Override
    public void login(String email, String password, String roleName) throws ApiException {
        api.get("/login");
        HttpResponse<String> r = api.postForm("/login", Map.of("username", email, "password", password, "role", roleName));
        String location = r.headers().firstValue("Location").orElse("");
        if (location.contains("/mfa")) { api.get("/mfa"); return; }
        if (location.contains("roleMismatch")) throw new ApiException(401, "Selected role does not match this account.");
        if (location.contains("disabled")) throw new ApiException(401, "Your account is currently disabled. Please contact an administrator.");
        throw new ApiException(401, "Sign-in failed. Check your email and password.");
    }

    @Override
    public Session verifyMfa(String code) throws ApiException {
        Map<String, Object> m = api.post("/mfa", Map.of("code", code));
        if (m.get("error") != null) throw new ApiException(401, String.valueOf(m.get("error")));
        String target = String.valueOf(m.getOrDefault("redirect", ""));
        if (!target.startsWith("/dashboard")) throw new ApiException(401, "Verification failed or expired. Please sign in again.");
        String path = String.valueOf(api.get("/dashboard").getOrDefault("redirect", ""));
        Map<String, Object> dash = api.get(path);
        return new Session(String.valueOf(dash.get("meName")), String.valueOf(dash.get("meRole")), path.substring(path.lastIndexOf('/') + 1));
    }

    @Override
    public void logout() {
        try { api.postForm("/logout", Map.of()); } catch (ApiException ignored) { /* the session is discarded either way */ }
    }
}
