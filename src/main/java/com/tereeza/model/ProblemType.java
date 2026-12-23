package com.tereeza.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "problem_type")
public class ProblemType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Column(nullable = false, length = 80)
    private String label;

    @Column(nullable = false)
    private boolean urgent;

    @Column(name = "agency_id")
    private Long agencyId;

    @Column(nullable = false)
    private boolean active = true;

    public ProblemType() {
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

    public boolean isActive() {
        return active;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public void setUrgent(boolean urgent) {
        this.urgent = urgent;
    }

    public void setAgencyId(Long agencyId) {
        this.agencyId = agencyId;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
