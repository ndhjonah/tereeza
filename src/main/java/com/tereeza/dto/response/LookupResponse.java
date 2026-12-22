package com.tereeza.dto.response;

import java.util.List;

public record LookupResponse(List<ProblemTypeOption> problemTypes, List<DistrictOption> districts) {

    public record ProblemTypeOption(String code, String label, boolean urgent) {
    }

    public record DistrictOption(long id, String name, double latitude, double longitude) {
    }
}
