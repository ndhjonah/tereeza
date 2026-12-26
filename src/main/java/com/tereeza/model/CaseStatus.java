package com.tereeza.model;

public enum CaseStatus {
    RECEIVED("Received"),
    SENT_TO_OFFICE("Sent to the office"),
    BEING_FIXED("Being fixed"),
    FIXED("Fixed"),
    NOT_ACCEPTED("Not accepted");

    private final String label;

    CaseStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public boolean isOpen() {
        return this != FIXED && this != NOT_ACCEPTED;
    }
}
