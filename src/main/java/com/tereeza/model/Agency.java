package com.tereeza.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "agency")
public class Agency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "reward_amount_ugx", nullable = false)
    private int rewardAmountUgx = 1000;

    @Column(nullable = false)
    private boolean active = true;

    public Agency() {
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public int getRewardAmountUgx() {
        return rewardAmountUgx;
    }

    public boolean isActive() {
        return active;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setRewardAmountUgx(int rewardAmountUgx) {
        this.rewardAmountUgx = rewardAmountUgx;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
