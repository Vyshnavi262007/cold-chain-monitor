package com.coldchain.gui;

import java.util.LinkedHashMap;
import java.util.Map;

public class ReportService implements Contracts.ReportOperations {
    private final ApiClient api;

    public ReportService(ApiClient api) { this.api = api; }

    private static Map<String, String> params(String type, String from, String to, String q) {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("type", type); p.put("from", from); p.put("to", to); p.put("q", q);
        return p;
    }

    @Override public Map<String, Object> dashboard(String slug) throws ApiException { return api.get("/dashboard/" + slug); }

    @Override public Map<String, Object> report(String type, String from, String to, String q, int page) throws ApiException {
        Map<String, String> p = params(type, from, to, q);
        p.put("page", String.valueOf(page));
        return api.get(ApiClient.query("/reports", p));
    }

    @Override public byte[] exportCsv(String type, String from, String to, String q) throws ApiException {
        return api.getBytes(ApiClient.query("/reports/export.csv", params(type, from, to, q)));
    }
}
