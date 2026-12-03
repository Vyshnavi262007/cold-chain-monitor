package com.coldchain.gui;

/** Composition root for the GUI: one ApiClient shared by all services of a login session. */
public final class Services {
    private final Contracts.AuthenticationService auth;
    private final Contracts.ShipmentOperations shipments;
    private final Contracts.InventoryOperations inventory;
    private final Contracts.AlertOperations alerts;
    private final Contracts.UserOperations users;
    private final Contracts.ReportOperations reports;

    public Services(ApiClient api) {
        this.auth = new AuthService(api);
        this.shipments = new ShipmentService(api);
        this.inventory = new InventoryService(api);
        this.alerts = new AlertService(api);
        this.users = new UserService(api);
        this.reports = new ReportService(api);
    }

    public Contracts.AuthenticationService auth() { return auth; }
    public Contracts.ShipmentOperations shipments() { return shipments; }
    public Contracts.InventoryOperations inventory() { return inventory; }
    public Contracts.AlertOperations alerts() { return alerts; }
    public Contracts.UserOperations users() { return users; }
    public Contracts.ReportOperations reports() { return reports; }
}
