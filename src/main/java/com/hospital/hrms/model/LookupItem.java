package com.hospital.hrms.model;

public class LookupItem {
    private final long id;
    private final String displayName;

    public LookupItem(long id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    public long getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
