package com.coldchain.gui;

import java.awt.Color;
import java.util.function.Consumer;

/** One dashboard class per role. Each overrides the hooks of BaseDashboardPanel; the data itself comes from the backend. */
final class RoleDashboards {
    private RoleDashboards() {}

    /** Factory: maps the backend's dashboard slug to the matching subclass. */
    static BaseDashboardPanel create(String slug, Services s, Consumer<String> nav) {
        return switch (slug) {
            case "admin" -> new AdminDashboard(s, nav);
            case "warehouse" -> new WarehouseDashboard(s, nav);
            case "transport" -> new TransportDashboard(s, nav);
            case "driver" -> new DriverDashboard(s, nav);
            case "hospital" -> new HospitalDashboard(s, nav);
            case "supplier" -> new SupplierDashboard(s, nav);
            case "inspector" -> new InspectorDashboard(s, nav);
            default -> throw new IllegalArgumentException("Unknown dashboard: " + slug);
        };
    }

    static final class AdminDashboard extends BaseDashboardPanel {
        AdminDashboard(Services s, Consumer<String> n) { super(s, "admin", n); }
        @Override protected String audienceNote() { return "Administrator: users, roles and system-wide oversight."; }
        @Override protected Color accent() { return Theme.NAVY; }
    }
    static final class WarehouseDashboard extends BaseDashboardPanel {
        WarehouseDashboard(Services s, Consumer<String> n) { super(s, "warehouse", n); }
        @Override protected String audienceNote() { return "Warehouse Manager: stock levels, batch expiry and dispatch."; }
    }
    static final class TransportDashboard extends BaseDashboardPanel {
        TransportDashboard(Services s, Consumer<String> n) { super(s, "transport", n); }
        @Override protected String audienceNote() { return "Transport Manager: shipments on the road, delays and assignments."; }
    }
    static final class DriverDashboard extends BaseDashboardPanel {
        DriverDashboard(Services s, Consumer<String> n) { super(s, "driver", n); }
        @Override protected String audienceNote() { return "Driver: only the shipments assigned to you."; }
        @Override protected Color accent() { return new Color(0x0e7490); }
    }
    static final class HospitalDashboard extends BaseDashboardPanel {
        HospitalDashboard(Services s, Consumer<String> n) { super(s, "hospital", n); }
        @Override protected String audienceNote() { return "Hospital Staff: incoming shipments addressed to you and receipts."; }
        @Override protected Color accent() { return new Color(0x0e7490); }
    }
    static final class SupplierDashboard extends BaseDashboardPanel {
        SupplierDashboard(Services s, Consumer<String> n) { super(s, "supplier", n); }
        @Override protected String audienceNote() { return "Supplier: your products, stock and their shipments."; }
    }
    static final class InspectorDashboard extends BaseDashboardPanel {
        InspectorDashboard(Services s, Consumer<String> n) { super(s, "inspector", n); }
        @Override protected String audienceNote() { return "Quality Inspector: excursions, compliance and investigations."; }
        @Override protected Color accent() { return Theme.RED; }
    }
}
