package com.tereeza.reference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "problem_type")
public class ProblemType {

    @Id
    private Long id;

    @Column(nullable = false)
    private String code;

    @Column(nullable = false)
    private String label;

    @Column(nullable = false)
    private boolean urgent;

    @Column(name = "agency_id")
    private Long agencyId;

    @Column(nullable = false)
    private boolean active;

    protected ProblemType() {
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public boolean isUrgent() {
        return urgent;
    }

    public Long getAgencyId() {
        return agencyId;
    }
}
