package com.tereeza.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DistrictRequest(
        @NotBlank @Size(max = 80) String name,
        @DecimalMin("-4.5") @DecimalMax("4.5") double latitude,
        @DecimalMin("29.0") @DecimalMax("35.5") double longitude) {
}
