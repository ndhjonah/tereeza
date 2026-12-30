package com.tereeza.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
public record CloseCaseRequest(
        @NotNull @DecimalMin(value = "-1.6", message = "Location must be inside Uganda")
        @DecimalMax(value = "4.3", message = "Location must be inside Uganda") Double latitude,
        @NotNull @DecimalMin(value = "29.5", message = "Location must be inside Uganda")
        @DecimalMax(value = "35.1", message = "Location must be inside Uganda") Double longitude,
        @Size(max = 500, message = "Keep the note under 500 characters") String note) {
}
