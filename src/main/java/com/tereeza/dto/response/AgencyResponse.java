package com.tereeza.dto.response;

import com.tereeza.model.Agency;

public record AgencyResponse(long id, String code, String name, int rewardAmountUgx, boolean active) {

    public static AgencyResponse of(Agency a) {
        return new AgencyResponse(a.getId(), a.getCode(), a.getName(), a.getRewardAmountUgx(), a.isActive());
    }
}
