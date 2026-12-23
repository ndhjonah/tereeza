package com.tereeza.dto.response;

import com.tereeza.model.District;

public record DistrictResponse(long id, String name, double latitude, double longitude, boolean active) {

    public static DistrictResponse of(District d) {
        return new DistrictResponse(d.getId(), d.getName(), d.getLatitude(), d.getLongitude(), d.isActive());
    }
}
