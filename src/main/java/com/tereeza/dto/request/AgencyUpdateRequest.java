package com.tereeza.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AgencyUpdateRequest(
        @NotBlank @Size(max = 120) String name,
        @Min(0) int rewardAmountUgx) {
}
