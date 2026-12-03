package com.coldchain.gui;

/** Immutable information about the signed-in user. The role is taken from the backend, never chosen by the GUI. */
public final class Session {
    private final String name;
    private final String roleLabel;
    private final String slug;

    public Session(String name, String roleLabel, String slug) { this.name = name; this.roleLabel = roleLabel; this.slug = slug; }

    public String displayName() { return name; }
    public String roleLabel() { return roleLabel; }
    public String dashboardSlug() { return slug; }
}
