package com.tereeza.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProblemTypeRequest(
        @NotBlank @Size(min = 2, max = 40) String code,
        @NotBlank @Size(max = 80) String label,
        boolean urgent,
        @NotNull Long agencyId) {
}