package com.coldchain.gui;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Minimal JSON reader: objects become LinkedHashMap, arrays ArrayList, integers Long, decimals Double. */
final class Json {
    private final String s;
    private int i;

    private Json(String s) { this.s = s; }

    static Object parse(String text) {
        Json j = new Json(text);
        Object v = j.value();
        j.ws();
        if (j.i != j.s.length()) throw new IllegalArgumentException("Unexpected trailing JSON");
        return v;
    }

    private void ws() { while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++; }

    private Object value() {
        ws();
        switch (s.charAt(i)) {
            case '{': return obj();
            case '[': return arr();
            case '"': return str();
            case 't': i += 4; return Boolean.TRUE;
            case 'f': i += 5; return Boolean.FALSE;
            case 'n': i += 4; return null;
            default: return num();
        }
    }

    private Map<String, Object> obj() {
        Map<String, Object> m = new LinkedHashMap<>();
        i++; ws();
        if (s.charAt(i) == '}') { i++; return m; }
        while (true) {
            ws(); String k = str(); ws(); i++;
            m.put(k, value()); ws();
            if (s.charAt(i++) == '}') return m;
        }
    }

    private List<Object> arr() {
        List<Object> l = new ArrayList<>();
        i++; ws();
        if (s.charAt(i) == ']') { i++; return l; }
        while (true) {
            l.add(value()); ws();
            if (s.charAt(i++) == ']') return l;
        }
    }

    private String str() {
        StringBuilder b = new StringBuilder();
        i++;
        while (true) {
            char c = s.charAt(i++);
            if (c == '"') return b.toString();
            if (c != '\\') { b.append(c); continue; }
            char e = s.charAt(i++);
            switch (e) {
                case 'n': b.append('\n'); break;
                case 't': b.append('\t'); break;
                case 'r': b.append('\r'); break;
                case 'b': b.append('\b'); break;
                case 'f': b.append('\f'); break;
                case 'u': b.append((char) Integer.parseInt(s.substring(i, i + 4), 16)); i += 4; break;
                default: b.append(e);
            }
        }
    }

    private Object num() {
        int st = i;
        while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) i++;
        String t = s.substring(st, i);
        if (t.isEmpty()) throw new IllegalArgumentException("Bad JSON at " + st);
        return t.contains(".") || t.contains("e") || t.contains("E") ? (Object) Double.valueOf(t) : (Object) Long.valueOf(t);
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> map(Object o) { return o instanceof Map ? (Map<String, Object>) o : new LinkedHashMap<>(); }

    @SuppressWarnings("unchecked")
    static List<Object> list(Object o) { return o instanceof List ? (List<Object>) o : new ArrayList<>(); }

    static List<Map<String, Object>> rows(Object o) {
        List<Map<String, Object>> r = new ArrayList<>();
        for (Object x : list(o)) if (x instanceof Map) r.add(map(x));
        return r;
    }

    /** Converts a backend timestamp (ISO with offset) to the local "yyyy-MM-ddTHH:mm" form the backend form fields expect; "" if unparsable. */
    static String localMinute(Object o) {
        if (o == null) return "";
        String t = String.valueOf(o);
        try {
            return java.time.OffsetDateTime.parse(t).atZoneSameInstant(java.time.ZoneId.systemDefault()).toLocalDateTime().truncatedTo(java.time.temporal.ChronoUnit.MINUTES).toString();
        } catch (RuntimeException e) {
            try { return java.time.LocalDateTime.parse(t).truncatedTo(java.time.temporal.ChronoUnit.MINUTES).toString(); } catch (RuntimeException e2) { return ""; }
        }
    }

    /** Numeric value of a JSON number or numeric string, or NaN. */
    static double number(Object o) {
        if (o instanceof Number n) return n.doubleValue();
        try { return o == null ? Double.NaN : Double.parseDouble(String.valueOf(o)); } catch (NumberFormatException e) { return Double.NaN; }
    }

    /** Display text for a JSON value. */
    static String text(Object o) {
        if (o == null) return "";
        if (o instanceof Double d) return new BigDecimal(d.toString()).stripTrailingZeros().toPlainString();
        String t = String.valueOf(o);
        if (t.length() > 16 && t.charAt(10) == 'T' && Character.isDigit(t.charAt(0))) return t.substring(0, 10) + " " + t.substring(11, 16);
        return t;
    }
}
