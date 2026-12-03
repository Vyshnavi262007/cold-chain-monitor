package com.coldchain.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Client-side logic of the product/shipment/user edit screens and the readings chart (no backend or display needed). */
class EditFeaturesTest {
    private static Map<String, String> with(Map<String, String> m, String k, String v) { Map<String, String> c = new LinkedHashMap<>(m); c.put(k, v); return c; }

    private final Map<String, String> shipment = Map.of("quantity", "5", "origin", "Bengaluru", "destination", "Chennai", "expected", "2099-01-01T10:00", "instructions", "");
    private final Map<String, String> product = Map.of("name", "Vax", "category", "Vaccine", "unit", "vials", "reorderLevel", "20", "minTemp", "2", "maxTemp", "8", "minHumidity", "30", "maxHumidity", "60");

    @Test void shipmentEditRules() {
        assertNull(ShipmentDialog.validateEdit(shipment));
        assertNotNull(ShipmentDialog.validateEdit(with(shipment, "quantity", "0")));
        assertNotNull(ShipmentDialog.validateEdit(with(shipment, "quantity", "x")));
        assertNotNull(ShipmentDialog.validateEdit(with(shipment, "destination", "Bengaluru")));
        assertNotNull(ShipmentDialog.validateEdit(with(shipment, "expected", "2001-01-01T10:00")));
        assertNotNull(ShipmentDialog.validateEdit(with(shipment, "expected", "soon")));
    }

    @Test void productEditRules() {
        assertNull(InventoryPanel.validateProduct(product));
        assertNotNull(InventoryPanel.validateProduct(with(product, "minTemp", "9")));
        assertNotNull(InventoryPanel.validateProduct(with(product, "maxHumidity", "101")));
        assertNotNull(InventoryPanel.validateProduct(with(product, "reorderLevel", "-1")));
        assertNotNull(InventoryPanel.validateProduct(with(product, "minTemp", "abc")));
    }

    @Test void userEditRules() {
        assertNull(UsersPanel.validateUser("Ann Lee", "ann@example.org"));
        assertNotNull(UsersPanel.validateUser("", "ann@example.org"));
        assertNotNull(UsersPanel.validateUser("Ann", "not-an-email"));
        assertNotNull(UsersPanel.validateUser("x".repeat(101), "a@b.co"));
    }

    @Test void timestampIsConvertedForTheEditForm() {
        assertEquals(16, Json.localMinute("2026-10-27T12:41:09.000+00:00").length());
        assertEquals("", Json.localMinute("garbage"));
        assertEquals(4.5, Json.number("4.5"));
    }

    @Test void chartUsesOnlyReadingsWithValues() {
        List<Map<String, Object>> rows = Json.rows(Json.parse("[{\"temperature\":4.5},{\"temperature\":null},{\"temperature\":6}]"));
        assertEquals(2, ReadingsChart.values(rows, "temperature").size());
    }
}
