package com.tereeza.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProblemTypeRequest(
        @NotBlank @Pattern(regexp = "^[A-Z0-9_]{2,40}$", message = "Use 2 to 40 capital letters, digits or underscores") String code,
        @NotBlank @Size(max = 80) String label,
        boolean urgent,
        @NotNull Long agencyId) {
}
