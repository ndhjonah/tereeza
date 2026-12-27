package com.tereeza.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record NewReportRequest(
        @NotNull UUID submissionId,
        @NotBlank @Size(max = 40) String problemTypeCode,
        @NotNull Long districtId,
        @NotNull @DecimalMin(value = "-1.6", message = "Location must be inside Uganda")
        @DecimalMax(value = "4.3", message = "Location must be inside Uganda") Double latitude,
        @NotNull @DecimalMin(value = "29.5", message = "Location must be inside Uganda")
        @DecimalMax(value = "35.1", message = "Location must be inside Uganda") Double longitude,
        @Size(max = 200, message = "Keep the landmark under 200 characters") String landmark,
        @Size(max = 1000, message = "Keep the note under 1000 characters") String note) {
}