package com.coldchain.gui;

import java.util.Map;

public class AlertService implements Contracts.AlertOperations {
    private final ApiClient api;

    public AlertService(ApiClient api) { this.api = api; }

    @Override public Map<String, Object> list(String status) throws ApiException { return api.get(ApiClient.query("/alerts", Map.of("status", status))); }
    @Override public ActionResult acknowledge(long id) throws ApiException { return ActionResult.of(api.post("/alerts/" + id + "/acknowledge", Map.of())); }
    @Override public ActionResult addNote(long id, String note) throws ApiException { return ActionResult.of(api.post("/alerts/" + id + "/note", Map.of("note", note))); }
    @Override public ActionResult resolve(long id, String note) throws ApiException { return ActionResult.of(api.post("/alerts/" + id + "/resolve", Map.of("note", note))); }
}
