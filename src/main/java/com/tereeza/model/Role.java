package com.tereeza.model;

public enum Role {
    ADMIN,
    AGENCY_ADMIN,
    SUPERVISOR,
    TECHNICIAN,
    REPORTER;

    public boolean isAgencyStaff() {
        return this == AGENCY_ADMIN || this == SUPERVISOR || this == TECHNICIAN;
    }
}
