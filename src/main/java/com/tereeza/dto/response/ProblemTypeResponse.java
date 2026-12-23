package com.tereeza.dto.response;

import com.tereeza.model.ProblemType;

public record ProblemTypeResponse(long id, String code, String label, boolean urgent, Long agencyId, boolean active) {

    public static ProblemTypeResponse of(ProblemType p) {
        return new ProblemTypeResponse(p.getId(), p.getCode(), p.getLabel(), p.isUrgent(), p.getAgencyId(), p.isActive());
    }
}
