package com.tereeza.model;

public enum EventType {
    CASE_OPENED("Case opened"),
    REPORT_JOINED("Another report was added"),
    ASSIGNED("Assigned to a technician"),
    NOTE_ADDED("Progress note"),
    FIXED("Marked as fixed"),
    REJECTED("Not accepted"),
    REOPENED("Reopened"),
    ESCALATED("Nobody took this case in time");

    private final String label;

    EventType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
