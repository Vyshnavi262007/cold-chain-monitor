package com.coldchain.gui;

import java.util.Map;

public class InventoryService implements Contracts.InventoryOperations {
    private final ApiClient api;

    public InventoryService(ApiClient api) { this.api = api; }

    @Override public Map<String, Object> list(String q, String filter) throws ApiException { return api.get(ApiClient.query("/inventory", Map.of("q", q, "filter", filter))); }
    @Override public ActionResult addProduct(Map<String, String> f) throws ApiException { return ActionResult.of(api.post("/inventory/products", f)); }
    @Override public ActionResult updateProduct(long id, Map<String, String> f) throws ApiException { return ActionResult.of(api.post("/inventory/products/" + id + "/update", f)); }
    @Override public ActionResult deleteProduct(long id) throws ApiException { return ActionResult.of(api.post("/inventory/products/" + id + "/delete", Map.of())); }
    @Override public ActionResult addBatch(Map<String, String> f) throws ApiException { return ActionResult.of(api.post("/inventory/batches", f)); }
    @Override public ActionResult updateBatch(long id, Map<String, String> f) throws ApiException { return ActionResult.of(api.post("/inventory/batches/" + id + "/update", f)); }
    @Override public ActionResult deleteBatch(long id) throws ApiException { return ActionResult.of(api.post("/inventory/batches/" + id + "/delete", Map.of())); }
}
