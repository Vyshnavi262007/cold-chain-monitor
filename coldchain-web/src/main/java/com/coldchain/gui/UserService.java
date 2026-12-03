package com.coldchain.gui;

import java.util.Map;

public class UserService implements Contracts.UserOperations {
    private final ApiClient api;

    public UserService(ApiClient api) { this.api = api; }

    @Override public Map<String, Object> list(String q) throws ApiException { return api.get(ApiClient.query("/users", Map.of("q", q))); }
    @Override public ActionResult create(Map<String, String> f) throws ApiException { return ActionResult.of(api.post("/users", f)); }
    @Override public ActionResult edit(long id, String name, String email) throws ApiException { return ActionResult.of(api.post("/users/" + id + "/edit", Map.of("name", name, "email", email))); }
    @Override public ActionResult setActive(long id, boolean active) throws ApiException { return ActionResult.of(api.post("/users/" + id + "/active", Map.of("active", String.valueOf(active)))); }
    @Override public ActionResult setRole(long id, String role) throws ApiException { return ActionResult.of(api.post("/users/" + id + "/role", Map.of("role", role))); }
    @Override public ActionResult resetPassword(long id) throws ApiException { return ActionResult.of(api.post("/users/" + id + "/reset-password", Map.of())); }
}
