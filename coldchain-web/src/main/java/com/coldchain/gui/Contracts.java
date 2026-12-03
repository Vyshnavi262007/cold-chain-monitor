package com.coldchain.gui;

import java.util.List;
import java.util.Map;

/** Abstraction layer: the contracts the screens depend on. Implementations talk to the backend through ApiClient. */
public final class Contracts {
    private Contracts() {}

    public interface AuthenticationService {
        List<String> availableRoles() throws ApiException;
        void login(String email, String password, String roleName) throws ApiException;
        Session verifyMfa(String code) throws ApiException;
        void logout();
    }

    public interface ShipmentOperations {
        Map<String, Object> list(String q, String status) throws ApiException;
        Map<String, Object> details(long id) throws ApiException;
        Map<String, Object> newForm() throws ApiException;
        ActionResult create(Map<String, String> fields) throws ApiException;
        ActionResult updateStatus(long id, String to, String note) throws ApiException;
        ActionResult deliver(long id, String received, String note) throws ApiException;
        ActionResult assign(long id, String driverId, String transportManagerId) throws ApiException;
        ActionResult edit(long id, Map<String, String> fields) throws ApiException;
    }

    public interface InventoryOperations {
        Map<String, Object> list(String q, String filter) throws ApiException;
        ActionResult addProduct(Map<String, String> fields) throws ApiException;
        ActionResult updateProduct(long id, Map<String, String> fields) throws ApiException;
        ActionResult deleteProduct(long id) throws ApiException;
        ActionResult addBatch(Map<String, String> fields) throws ApiException;
        ActionResult updateBatch(long id, Map<String, String> fields) throws ApiException;
        ActionResult deleteBatch(long id) throws ApiException;
    }

    public interface AlertOperations {
        Map<String, Object> list(String status) throws ApiException;
        ActionResult acknowledge(long id) throws ApiException;
        ActionResult addNote(long id, String note) throws ApiException;
        ActionResult resolve(long id, String note) throws ApiException;
    }

    public interface UserOperations {
        Map<String, Object> list(String q) throws ApiException;
        ActionResult create(Map<String, String> fields) throws ApiException;
        ActionResult edit(long id, String name, String email) throws ApiException;
        ActionResult setActive(long id, boolean active) throws ApiException;
        ActionResult setRole(long id, String roleName) throws ApiException;
        ActionResult resetPassword(long id) throws ApiException;
    }

    public interface ReportOperations {
        Map<String, Object> dashboard(String slug) throws ApiException;
        Map<String, Object> report(String type, String from, String to, String q, int page) throws ApiException;
        byte[] exportCsv(String type, String from, String to, String q) throws ApiException;
    }
}
