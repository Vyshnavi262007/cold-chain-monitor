package com.coldchain.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class JsonTest {
    @Test void parsesNestedObjectsAndTypes() {
        Map<String, Object> m = Json.map(Json.parse("{\"a\":1,\"b\":2.50,\"c\":[\"x\",{\"d\":true}],\"e\":null,\"f\":\"q\\\"t\\n\"}"));
        assertEquals(1L, m.get("a"));
        assertEquals("2.5", Json.text(m.get("b")));
        assertEquals(2, Json.list(m.get("c")).size());
        assertEquals(Boolean.TRUE, Json.map(Json.list(m.get("c")).get(1)).get("d"));
        assertEquals("", Json.text(m.get("e")));
        assertEquals("q\"t\n", m.get("f"));
    }
    @Test void rowsKeepOnlyObjects() { assertEquals(1, Json.rows(Json.parse("[{\"a\":1},5]")).size()); }
    @Test void timestampsAreShortened() { assertEquals("2026-10-27 12:41", Json.text("2026-10-27T12:41:09.000+00:00")); }
    @Test void queryBuilderSkipsBlankAndEncodes() {
        String q = ApiClient.query("/shipments", Map.of("q", "a b", "status", ""));
        assertEquals("/shipments?q=a+b", q);
    }
    @Test void actionResultReadsFlashMessages() {
        assertTrue(ActionResult.of(Map.of("msg", "ok")).ok());
        assertEquals("bad", ActionResult.of(Map.of("err", "bad")).error());
    }
    @Test void roleNamesAreMadeReadable() { assertEquals("Warehouse Manager", Theme.pretty("WAREHOUSE_MANAGER")); assertEquals(List.of("A"), List.of("A")); }
}
