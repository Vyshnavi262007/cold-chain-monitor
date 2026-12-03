package com.coldchain.gui;

import java.util.LinkedHashMap;
import java.util.Map;

public class ShipmentService implements Contracts.ShipmentOperations {
    private final ApiClient api;

    public ShipmentService(ApiClient api) { this.api = api; }

    @Override public Map<String, Object> list(String q, String status) throws ApiException { return api.get(ApiClient.query("/shipments", Map.of("q", q, "status", status))); }
    @Override public Map<String, Object> details(long id) throws ApiException { return api.get("/shipments/" + id); }
    @Override public Map<String, Object> newForm() throws ApiException { return api.get("/shipments/new"); }
    @Override public ActionResult create(Map<String, String> f) throws ApiException { return ActionResult.of(api.post("/shipments", f)); }

    @Override public ActionResult updateStatus(long id, String to, String note) throws ApiException {
        return ActionResult.of(api.post("/shipments/" + id + "/status", Map.of("to", to, "note", note == null ? "" : note)));
    }
    @Override public ActionResult deliver(long id, String received, String note) throws ApiException {
        return ActionResult.of(api.post("/shipments/" + id + "/deliver", Map.of("received", received, "note", note == null ? "" : note)));
    }
    @Override public ActionResult edit(long id, Map<String, String> f) throws ApiException { return ActionResult.of(api.post("/shipments/" + id + "/edit", f)); }
    @Override public ActionResult assign(long id, String driverId, String tmId) throws ApiException {
        Map<String, String> f = new LinkedHashMap<>();
        if (driverId != null && !driverId.isBlank()) f.put("driverId", driverId);
        if (tmId != null && !tmId.isBlank()) f.put("transportManagerId", tmId);
        return ActionResult.of(api.post("/shipments/" + id + "/assign", f));
    }
}
