package com.coldchain.gui;

/** A failure talking to the backend, with a message that is safe to show to the user. */
public class ApiException extends Exception {
    private final int status;

    public ApiException(int status, String message) { super(message); this.status = status; }

    public int getStatus() { return status; }
}
