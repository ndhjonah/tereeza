package com.tereeza.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProblemTypeUpdateRequest(
        @NotBlank @Size(max = 80) String label,
        boolean urgent) {
}
