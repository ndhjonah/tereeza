package com.tereeza.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AgencyRequest(
        @NotBlank @Pattern(regexp = "^[A-Z0-9_]{2,20}$", message = "Use 2 to 20 capital letters, digits or underscores") String code,
        @NotBlank @Size(max = 120) String name,
        @Min(0) int rewardAmountUgx) {
}
