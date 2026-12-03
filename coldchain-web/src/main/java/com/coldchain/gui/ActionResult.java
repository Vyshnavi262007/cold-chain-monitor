package com.coldchain.gui;

import java.util.Map;

/** Outcome of a POST action: the backend's success message, validation error, or redirect target. */
public record ActionResult(String message, String error, String redirect) {
    static ActionResult of(Map<String, Object> m) {
        Object msg = m.get("msg"), err = m.get("err"), red = m.get("redirect");
        return new ActionResult(msg == null ? null : msg.toString(), err == null ? m.get("error") == null ? null : m.get("error").toString() : err.toString(), red == null ? null : red.toString());
    }

    public boolean ok() { return error == null || error.isBlank(); }
}
